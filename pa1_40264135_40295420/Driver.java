/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Kerly Titus
 */
public class Driver {

    public static void main(String[] args) {

        // 1) Activate the network (real network object with buffers)
        Network network = new Network("network");

        // 2) Create server + two client instances (send + receive)
        Server server = new Server();
        Client clientSend = new Client("sending");
        Client clientReceive = new Client("receiving");

        // 3) Wrap them into Threads
        Thread networkThread = new Thread(network);
        Thread serverThread = new Thread(server);
        Thread clientSendThread = new Thread(clientSend);
        Thread clientReceiveThread = new Thread(clientReceive);

        // 4) Start everything (order doesn't matter much, but this is stable)
        networkThread.start();
        serverThread.start();
        clientSendThread.start();
        clientReceiveThread.start();

        // Optional: wait for main workers to finish so program doesn't end early
        try {
            clientSendThread.join();
            clientReceiveThread.join();
            serverThread.join();
            networkThread.join();
        } catch (InterruptedException e) {
            System.out.println("Driver interrupted");
        }
    }
}
