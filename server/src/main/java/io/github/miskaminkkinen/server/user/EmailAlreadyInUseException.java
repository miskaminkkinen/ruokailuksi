package io.github.miskaminkkinen.server.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmailAlreadyInUseException extends RuntimeException{
    public EmailAlreadyInUseException(){
        super("Sähköposti on jo käytössä");
    }
}
