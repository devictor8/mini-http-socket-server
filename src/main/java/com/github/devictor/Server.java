package com.github.devictor;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.http.HttpRequest;
import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Function;


public class Server {
    private static final int port = 8080;
    private static Integer visitNumber = 0;
    private static String url = "https://www.youtube.com/watch?v=BAbBMbw8OAo";
    private static final HashMap<String, Function<Http, String>> endpoints = new HashMap<>();

    private Server() {}

    static void start() {
        try (ServerSocket server = new ServerSocket(8080)) {
            System.out.println("Servidor iniciado na porta " + port);


            endpoints.put("GET /", Server::redirectToUrl);
            endpoints.put("GET /statistics", Server::getStatistics);

            Server.apiGateway(server);
        } catch (IOException e) {
            System.out.println("Erro ao iniciar servidor: " + e);
            throw new RuntimeException("Falha ao iniciar servidor", e);
        }
    }

    private static void apiGateway(ServerSocket server) {
        while (true) {
            try {
                Socket request = server.accept();
                System.out.println("Conexão aceita de " + request.getRemoteSocketAddress());

                new Thread(() -> {
                    handleRequest(request);
                }).start();

            } catch (IOException e) {
                System.out.println("Erro ao aceitar conexão " + e);
            }
        }
    }

    private static void handleRequest(Socket request) {
        try (DataInputStream in = new DataInputStream(request.getInputStream());
             OutputStream out = request.getOutputStream()) {

            Http httpRequest = Http.setRequest(in);

            if (!httpRequest.isValid()) {
                out.write(sendError(400, "Bad Request").getBytes());
                return;
            }

            if (endpoints.containsKey(httpRequest.getRequestHeader())) {
                String response = endpoints.get(httpRequest.getRequestHeader()).apply(httpRequest);

                out.write(response.getBytes());
            } else  {
                out.write(sendError(404, "Not Found").getBytes());
            }

        } catch (SocketException e) {
            System.out.println("Erro no socket: " + e);
        } catch (IOException e) {
            System.out.println("Erro ao processar requisição " + e);
        }
    }

    private static String redirectToUrl(Http http) {
        visitNumber++;
        return "HTTP/1.1 " + 301 + " MOVED PERMANENTLY + \r\n" +
                "Location: " + url + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";
    }

    private static String getStatistics(Http http) {
        return sendSuccessResponse(200,
                "{\"mogadas no náutico\":" + visitNumber + "}");
    }

    static String sendError(int statusCode, String message) {
        return "HTTP/1.1 " + statusCode + " " + message + "\r\n" +
                "Content-Type: application/json\r\n" +
                "Connection: close\r\n" +
                "\r\n" +
                "{\"erro\":\"" + message + "\"}";
    }

    static String sendSuccessResponse(int statusCode, String json) {
        return "HTTP/1.1 " + statusCode + " OK\r\n" +
                "Content-Type: application/json\r\n" +
                "Connection: close\r\n" +
                "\r\n" +
                json;
    }
}