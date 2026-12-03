package com.mrtlptkn.demoapp01.step02;

// Item Process işlemlerindeki parsing durumlarını tek bir exception class ile yöneteceğiz.
// skip ederken ise bu exception sınıfını kaydı atlatmak amaçlı kullanacağız.


public class InvalidOrderException extends RuntimeException{

    public  InvalidOrderException(String message) {super(message);}
}
