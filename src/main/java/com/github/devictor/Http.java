package com.github.devictor;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;

public class Http {
    private String requestHeader;

    private Http() {}

    static public Http setRequest(DataInputStream reader) throws IOException {
        Http request = new Http();
        String firstLine = readNextLine(reader);
        System.out.println("first line: " + firstLine);

        if (firstLine.isEmpty()) {
            return request;
        }

        String[] headers = firstLine.split(" ");
        if (headers.length < 2) {
            return request;
        }

        request.requestHeader = headers[0] + " " + headers[1];

        return request;
    }

    public boolean isValid() {
        return requestHeader != null && !requestHeader.isEmpty();
    }
    public String getRequestHeader() {
        return requestHeader;
    }

    static private String readNextLine(DataInputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int data = in.read();
        while(data != '\n' && data != -1) {
            sb.append((char) data);
            data =  (char) in.read();
        }

        return sb.toString();
    }
}
