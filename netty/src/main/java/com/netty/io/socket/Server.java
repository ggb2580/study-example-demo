package com.netty.io.socket;


import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) throws IOException {
        try(ServerSocket serverSocket = new ServerSocket(8000))
        {
            System.out.println("服务端启动~~~");
            Socket socket = serverSocket.accept();
            BufferedReader bis = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String msg = bis.readLine();
            System.out.println("收到客户端消息："+msg);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(),true);
            writer.println(msg);
        }catch (IOException e)
        {
            e.printStackTrace();
        }

    }
}
