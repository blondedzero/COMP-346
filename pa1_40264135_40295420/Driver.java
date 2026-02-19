/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @author Kerly Titus
 */
public class Driver {

    public static void main(String[] args) {

        //Activate the network (the network object with buffers)
        Network network = new Network("network");

        //create server + two client instances (send + receive)
        Server server = new Server();
        Client clientSend = new Client("sending");
        Client clientReceive = new Client("receiving");

        //Wrap them into Threads
        Thread networkThread = new Thread(network);
        Thread serverThread = new Thread(server);
        Thread clientSendThread = new Thread(clientSend);
        Thread clientReceiveThread = new Thread(clientReceive);

        //start everything
        networkThread.start();
        serverThread.start();
        clientSendThread.start();
        clientReceiveThread.start();

        //OR wait for main workers to finish so program doesn't end early
        try {
            clientSendThread.join();
            clientReceiveThread.join();
            serverThread.join();
            networkThread.join();
        } catch (InterruptedException e) {
            System.out.println("Driver interrupted");
        }
        System.out.println("\n================ EXECUTION TIMES ================");
        System.out.println("Client Sending Thread  : " + Client.sendTime + " ms");
        System.out.println("Server Thread          : " + Server.serverTime + " ms");
        System.out.println("Client Receiving Thread: " + Client.receiveTime + " ms");
        System.out.println("=================================================");

    }
}
