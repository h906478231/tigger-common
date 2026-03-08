package cn.tigger.ddd.demo.domain.api;

public interface CommandHandler<C, R> {

    R handle(C command);
}
