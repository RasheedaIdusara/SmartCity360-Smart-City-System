package lk.rasheeda.patterns.security;

public abstract class DataStreamDecorator implements DataStream{

    protected final DataStream wrappedStream;

    protected DataStreamDecorator(DataStream wrappedStream) {
        this.wrappedStream = wrappedStream;
    }




    @Override
    public byte[] readData() {
        return wrappedStream.readData();
    }

    @Override
    public String getDescription() {
        return wrappedStream.getDescription();
    }
}
