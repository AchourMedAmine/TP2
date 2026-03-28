package rt4.example;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import rt4.example.AlternatedMutexGrpc.*; //for stubs...
import rt4.example.AlternatedMutexProto.*; //for classes Request and Response
import io.grpc.netty.NettyServerBuilder;
import java.net.InetSocketAddress;


import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

public class AlternatedMutexServer extends AlternatedMutexGrpc.AlternatedMutexImplBase {
    private final AtomicInteger currentTurn = new AtomicInteger(0);

    @Override
    public void requestAccess(Request request, StreamObserver<Response> responseObserver) {

        String msgCli,msgServ;
        //réception du message envoyé par le client
        int processId = request.getProcessId();
        System.out.println("Request of Process "+processId+"...received");
        // Check if it's the process's turn
        //et préparer le message à envoyer au client
        if (currentTurn.get() == processId) {

            msgCli="Access granted to process " + processId;

            msgServ="--> Process "+processId+"...granted";
        } else {
            msgCli="Access denied. It's not your turn.";

            msgServ="--> Process "+processId+"...denied";
        }

        //préparer la réponse
        Response response = Response.newBuilder().setMessage(msgCli).build();
        //envoyer la réponse sous forme de flux
        responseObserver.onNext(response);
        //afficher un méssage sur le serveur serveur
        System.out.println(msgServ);

        responseObserver.onCompleted();
    }

    @Override
    public void releaseAccess(Request request, StreamObserver<Response> responseObserver) {
        //methode appelée si le process a eu le service (granted), pour passer au suivant process
        int processId = request.getProcessId();

        // Pass the turn to the next process
        currentTurn.set((currentTurn.get() + 1) % 3); // Assuming 3 processes (0, 1, 2)

        responseObserver.onNext(Response.newBuilder()
                .setMessage("Process " + processId + " released access. Turn passed.")
                .build());
        responseObserver.onCompleted();
    }

    public static void main(String[] args) throws IOException, InterruptedException {

        Server server = ServerBuilder.forPort(9090)
                .addService(new AlternatedMutexServer())
                .build();

    /*  Server server = NettyServerBuilder.forPort(9090);
        Server server = ServerBuilder.forPort(new InetSocketAddress("localhost", 9090))
                .addService(new AlternatedMutexServer())
                .build();
     */
        System.out.println("Server started at 0.0.0.0:9090"); //ecouter sur tous les port disponibles
        server.start();
        server.awaitTermination();
    }
}
