package cn.tigger.boot.core.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: Tigger.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class TiggerSerivceGrpc {

  private TiggerSerivceGrpc() {}

  public static final String SERVICE_NAME = "TiggerSerivce";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest,
      cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> getHellpMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "hellp",
      requestType = cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest.class,
      responseType = cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest,
      cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> getHellpMethod() {
    io.grpc.MethodDescriptor<cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest, cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> getHellpMethod;
    if ((getHellpMethod = TiggerSerivceGrpc.getHellpMethod) == null) {
      synchronized (TiggerSerivceGrpc.class) {
        if ((getHellpMethod = TiggerSerivceGrpc.getHellpMethod) == null) {
          TiggerSerivceGrpc.getHellpMethod = getHellpMethod =
              io.grpc.MethodDescriptor.<cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest, cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "hellp"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse.getDefaultInstance()))
              .setSchemaDescriptor(new TiggerSerivceMethodDescriptorSupplier("hellp"))
              .build();
        }
      }
    }
    return getHellpMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static TiggerSerivceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceStub>() {
        @java.lang.Override
        public TiggerSerivceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TiggerSerivceStub(channel, callOptions);
        }
      };
    return TiggerSerivceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static TiggerSerivceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceBlockingStub>() {
        @java.lang.Override
        public TiggerSerivceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TiggerSerivceBlockingStub(channel, callOptions);
        }
      };
    return TiggerSerivceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static TiggerSerivceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TiggerSerivceFutureStub>() {
        @java.lang.Override
        public TiggerSerivceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TiggerSerivceFutureStub(channel, callOptions);
        }
      };
    return TiggerSerivceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void hellp(cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest request,
        io.grpc.stub.StreamObserver<cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getHellpMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service TiggerSerivce.
   */
  public static abstract class TiggerSerivceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return TiggerSerivceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service TiggerSerivce.
   */
  public static final class TiggerSerivceStub
      extends io.grpc.stub.AbstractAsyncStub<TiggerSerivceStub> {
    private TiggerSerivceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TiggerSerivceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TiggerSerivceStub(channel, callOptions);
    }

    /**
     */
    public void hellp(cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest request,
        io.grpc.stub.StreamObserver<cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getHellpMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service TiggerSerivce.
   */
  public static final class TiggerSerivceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<TiggerSerivceBlockingStub> {
    private TiggerSerivceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TiggerSerivceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TiggerSerivceBlockingStub(channel, callOptions);
    }

    /**
     */
    public cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse hellp(cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getHellpMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service TiggerSerivce.
   */
  public static final class TiggerSerivceFutureStub
      extends io.grpc.stub.AbstractFutureStub<TiggerSerivceFutureStub> {
    private TiggerSerivceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TiggerSerivceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TiggerSerivceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse> hellp(
        cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getHellpMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_HELLP = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_HELLP:
          serviceImpl.hellp((cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest) request,
              (io.grpc.stub.StreamObserver<cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getHellpMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              cn.tigger.boot.core.grpc.TiggerProto.TiggerRequest,
              cn.tigger.boot.core.grpc.TiggerProto.TiggerResponse>(
                service, METHODID_HELLP)))
        .build();
  }

  private static abstract class TiggerSerivceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    TiggerSerivceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return cn.tigger.boot.core.grpc.TiggerProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("TiggerSerivce");
    }
  }

  private static final class TiggerSerivceFileDescriptorSupplier
      extends TiggerSerivceBaseDescriptorSupplier {
    TiggerSerivceFileDescriptorSupplier() {}
  }

  private static final class TiggerSerivceMethodDescriptorSupplier
      extends TiggerSerivceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    TiggerSerivceMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (TiggerSerivceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new TiggerSerivceFileDescriptorSupplier())
              .addMethod(getHellpMethod())
              .build();
        }
      }
    }
    return result;
  }
}
