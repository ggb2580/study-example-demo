package com.netty.io.socket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicInteger;

public class MutiThreadServer {
    public static void main(String[] args) throws IOException {
        System.out.println("服务端启动~~~");
        try(ServerSocket serverSocket = new ServerSocket(8080))
        {
            int i = 1;
            while (true)
            {
                Socket socket = serverSocket.accept();
                i = ++i;
                new Thread(()->{
                    try {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        String line = bufferedReader.readLine();
                        System.out.println("收到客户端消息："+line);
                        PrintWriter writer = new PrintWriter(socket.getOutputStream(),true);
                        writer.println(line+"来自服务端回发的消息");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).start();
            }
        }catch (IOException e)
        {
            e.printStackTrace();
        }
    }


}
