package rt4.example;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import rt4.example.AlternatedMutexGrpc.*; //stub
import rt4.example.AlternatedMutexProto.*; //Request , Response classes
import java.util.Scanner;


public class AlternatedMutexClient {
    public static void main(String[] args) {

     /*   if (args.length < 1) {
            System.err.println("Usage: AlternatedMutexClient <id>");
            System.exit(1);
        }

      */

        Scanner scanner=new Scanner(System.in);
        System.out.println("Donner l'id du processus:");
        String input = scanner.nextLine();
        int processId = Integer.parseInt(input); // Pass process ID as argument
        System.out.println("Client ID: " + processId );


        // Initialisation du canal gRPC
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        //obtenir une liaison avec le serveur (stub représete l'objet/servive AlternatedMutex chez le client)
        AlternatedMutexGrpc.AlternatedMutexBlockingStub stub = AlternatedMutexGrpc.newBlockingStub(channel);


        // Construire la requête
        Request request = Request.newBuilder().setProcessId(processId).build();
        // Envoyer la requête et recevoir la réponse
        //deux réponses possibles (Access granted to process /Access denied. It's not your turn.)
        Response response = stub.requestAccess(request);
        System.out.println("Response from server: " + response.getMessage());


        // Simulate resource usage
        if (response.getMessage().contains("granted")) {//si process granted
            try {
                Thread.sleep(2000); // Simulate work
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Release access: Construire une requête avec le processId et recevoir la réponse pour l'afficher
            //sur le client
            Response releaseResponse = stub.releaseAccess(Request.newBuilder()
                    .setProcessId(processId)
                    .build());
            System.out.println(releaseResponse.getMessage());
        }

        channel.shutdown();
    }
}



/* client minimale:
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class AlternatedMutexClient {
    public static void main(String[] args) {
        System.setProperty("java.util.logging.config.file", "logging.properties");
        try {
            ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                    .usePlaintext()
                    .build();

            System.out.println("Client connected successfully to localhost:9090");
            channel.shutdown();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
*/
