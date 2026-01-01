package com.mycompany.serverdindex;

import java.io.*;
import java.net.*;
import java.util.*;

public class ServerDindex {

    static class ClientInfo {
        String name;
        String address;
        int port;

        ClientInfo(String name, String address, int port) {
            this.name = name;
            this.address = address;
            this.port = port;
        }
    }

    public static void main(String[] args) {
        List<ClientInfo> clients = Collections.synchronizedList(new ArrayList<>());

        try (ServerSocket server = new ServerSocket(8000)) {
            System.out.println("🟢 Serveur d'index démarré sur le port 8000...");

            while (true) {
                Socket socket = server.accept();
                new Thread(() -> handleClient(socket, clients)).start();
            }
        } catch (Exception e) {
            System.out.println("❌ Erreur serveur : " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket, List<ClientInfo> clients) {
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            String name = in.readUTF();
            int port = in.readInt();
            String address = socket.getInetAddress().getHostAddress();

            synchronized (clients) {
                clients.add(new ClientInfo(name, address, port));
            }

            out.writeUTF("👋 Bonjour " + name + " ! Vous êtes enregistré avec succès.");

            while (true) {
                out.writeUTF("Voulez-vous voir la liste des clients connectés ? (oui/non)");
                String request = in.readUTF();

                if (request.equalsIgnoreCase("oui")) {
                    StringBuilder list = new StringBuilder("\n=== Clients connectés ===\n");
                    synchronized (clients) {
                        for (ClientInfo c : clients) {
                            list.append("- ").append(c.name)
                                .append(" | IP: ").append(c.address)
                                .append(" | Port: ").append(c.port)
                                .append("\n");
                        }
                    }

                    out.writeUTF(list.toString());
                    out.writeUTF("Quel client voulez-vous contacter ? (nom ou 'annuler')");
                    String targetName = in.readUTF();

                    if (!targetName.equalsIgnoreCase("annuler")) {
                        boolean found = false;
                        synchronized (clients) {
                            for (ClientInfo c : clients) {
                                if (c.name.equalsIgnoreCase(targetName)) {
                                    out.writeUTF(c.address + ":" + c.port);
                                    found = true;
                                    break;
                                }
                            }
                        }
                        if (!found) out.writeUTF("Client introuvable.");
                    }
                } else {
                    out.writeUTF("En attente d'autres commandes...");
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Client déconnecté : " + e.getMessage());
        }
    }
}
