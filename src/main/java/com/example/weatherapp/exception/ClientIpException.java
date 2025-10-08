package com.example.weatherapp.exception;

public class ClientException  extends RuntimeException{
    public ClientIpException(String message) {
        super(message);
    }

    public ClientIpException(String message, Throwable cause) {
        super(message, cause);
    }
}
