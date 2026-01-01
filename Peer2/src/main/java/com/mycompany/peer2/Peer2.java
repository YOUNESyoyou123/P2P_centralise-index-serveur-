package com.mycompany.peer2;
import java.io.*;
import java.net.*;
import java.util.*;




public class Peer2 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Entrez votre nom : ");
            String name = sc.nextLine();

            System.out.print("Entrez le port P2P pour recevoir des connexions : ");
            int peerPort = Integer.parseInt(sc.nextLine());

            // Démarre le serveur P2P dans un thread séparé
            new Thread(() -> startPeerServer(peerPort)).start();

            Socket s = new Socket("localhost", 8000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());

            out.writeUTF(name);
            out.writeInt(peerPort);

            System.out.println(in.readUTF());

            while (true) {
                System.out.println(in.readUTF());
                String response = sc.nextLine();
                out.writeUTF(response);

                String listOrMsg = in.readUTF();
                System.out.println(listOrMsg);

                if (listOrMsg.contains("Clients connectés")) {
                    System.out.print("Votre choix : ");
                    String target = sc.nextLine();
                    out.writeUTF(target);

                    String address = in.readUTF();
                    System.out.println("📡 Réponse du serveur : " + address);

                    if (!address.contains("Client introuvable") && !address.contains("annuler")) {
                        try {
                            String[] parts = address.split(":");
                            String ip = parts[0].trim();
                            int port = Integer.parseInt(parts[1].trim());

                            Socket peerSocket = new Socket(ip, port);
                            DataOutputStream peerOut = new DataOutputStream(peerSocket.getOutputStream());
                            peerOut.writeUTF("Salut,c'est " + "mohcen" + "!");
                            peerSocket.close();

                            System.out.println("✅ Message envoyé au peer " + target);
                        } catch (Exception e) {
                            System.out.println("❌ Erreur de connexion au peer : " + e.getMessage());
                        }
                    }
                } else {
                    System.out.println(in.readUTF());
                }
            }

        } catch (Exception e) {
            System.out.println("Erreur client : " + e.getMessage());
        }
    }

    public static void startPeerServer(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("🟢 Serveur P2P en écoute sur le port " + port);
            while (true) {
                Socket s = serverSocket.accept();
                DataInputStream in = new DataInputStream(s.getInputStream());
                String msg = in.readUTF();
                System.out.println("Message reçu : " + msg);
                s.close();
            }
        } catch (Exception e) {
            System.out.println("Erreur serveur peer : " + e.getMessage());
        }
    }
}



