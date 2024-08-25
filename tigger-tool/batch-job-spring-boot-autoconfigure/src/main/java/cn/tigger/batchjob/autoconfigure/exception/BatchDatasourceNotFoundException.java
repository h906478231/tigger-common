package cn.tigger.batchjob.autoconfigure.exception;

/**
 *
 * @author tigger
 * 2023/11/29 13:37
 **/
public class BatchDatasourceNotFoundException extends RuntimeException{
    public BatchDatasourceNotFoundException(String message) {
        super(message);
    }
}
