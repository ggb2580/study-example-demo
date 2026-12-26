package com.netty.io.socket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Client {
    public static void main(String[] args) throws IOException {
//        try (Socket socket = new Socket("127.0.0.1", 8000))
//        {
//            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
//            out.println("你好");
//            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//            System.out.println("服务端回复："+reader.readLine());
//
//        }catch (Exception e){
//            e.printStackTrace();
//        }
        mutiThreadClient();
    }
    public static void mutiThreadClient()
    {
        int i = 10;
        while (i-->0)
        {
            new Thread(()->{
                try( Socket socket =  new Socket("127.0.0.1",8080))
                {
                    PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
                    out.println("来自客户端");
                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String line = reader.readLine();
                    System.out.println("客户端收到服务端消息："+line);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }
}
