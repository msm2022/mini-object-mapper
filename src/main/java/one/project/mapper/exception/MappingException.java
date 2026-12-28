package one.project.mapper.exception;

public class MappingException extends Exception{
    public MappingException(String errorMessage){
        super(errorMessage);
    }

    public MappingException(String errorMessage, Throwable cause){
        super(errorMessage, cause);
    }
}
