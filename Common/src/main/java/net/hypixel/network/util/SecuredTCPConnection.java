package net.hypixel.network.util;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class SecuredTCPConnection implements AutoCloseable {
    private final Socket socket;
    private EncryptionProvider encryptionProvider = null;

    private final ReentrantLock fillLock = new ReentrantLock(); //Allows access to fill
    private final Object bufferLock = new Object(); //Allows changing bufferPos, and buffer structure
    private final Object blockingNextLock = new Object(); //Allows access to next(blocking=true)
    public volatile boolean compressionEnabled = false;

    private Runnable disconnectCallback = null;

    private final byte[] buffer;
    private int bufferPos;
    private final AtomicInteger bufferLength = new AtomicInteger();

    public SecuredTCPConnection(Socket socket, int bufferSize) {
        this.socket = socket;
        try {
            socket.setTcpNoDelay(true);
        } catch (SocketException e) {
            e.printStackTrace();
        }
        this.buffer = new byte[bufferSize];
    }

    public SecuredTCPConnection(Socket socket) {
        this(socket, 65536);
    }

    public void setDisconnectCallback(Runnable callback) {
        this.disconnectCallback = callback;
    }

    public Socket getSocket() {
        return socket;
    }

    public void setEncryptionProvider(EncryptionProvider provider) {
        this.encryptionProvider = provider;
    }

    public EncryptionProvider getEncryptionProvider() {
        return this.encryptionProvider;
    }

    private int left() {
        return this.bufferLength.get() - this.bufferPos;
    }

    /**
     * Reads the next packet from the buffer.
     *
     * @return The next packet, or null if there is none.
     */
    private GravSerializer next0() {
        byte[] data;
        synchronized (bufferLock) { //Allows modifying bufferPos and the buffer structure (only modifies bufferPos though)

            int mark = bufferPos;

            if (left() < 4) {
                return null;
            }

            //Read size
            int size = 0;
            for (int i = 0; i < 4; ++i) {
                size |= buffer[bufferPos++] << i * 8 & 255 << i * 8;
            }

            //Read data
            if (left() < size) {
                bufferPos = mark;
                if (left() + (buffer.length - bufferLength.get()) < size) {
                    throw new IllegalStateException("Received data (" + (size + 4) + ") is more than buffer length (" + buffer.length + ")!");
                }
                return null;
            }

            //Copy data from buffer
            data = new byte[size];
            System.arraycopy(buffer, bufferPos, data, 0, size);

            bufferPos += size;

            //Decrypt if necessary
            if (encryptionProvider != null) {
                data = encryptionProvider.decrypt(data);
            }

            if (data == null)
                throw new IllegalStateException();
        }
        if (compressionEnabled) data = StandardCompressor.instance.decompress(data);
        return new GravSerializer(data);
    }

    /**
     * Fill the buffer with data from the socket.
     *
     * @param block Whether to block if the buffer is already being filled.
     * @throws IOException If the socket is closed.
     */
    private void fill(boolean block) throws IOException {

        //Behaviour
        //blocking: fill and wait or just wait
        //non-blocking: fill or skip if blocked

        if (block) {
            fillLock.lock();
        } else {
            if (!fillLock.tryLock()) {
                return;
            }
        }
        try {

            //Compact (move everything to the left side of the buffer)
            synchronized (bufferLock) { //Try to get permission to change the buffer's structure
                if (bufferPos != 0) {
                    int size = left();
                    System.arraycopy(buffer, bufferPos, buffer, 0, size);
                    bufferPos = 0;
                    bufferLength.set(size);
                }
            }

            int available = socket.getInputStream().available();
            int n;
            try {
                int bufferDataEnd = bufferLength.get();
                int maxReadLength = buffer.length - bufferDataEnd;
                n = socket.getInputStream().read(buffer, bufferDataEnd, block ? maxReadLength : Math.min(available, maxReadLength));
            } catch (IndexOutOfBoundsException e) {
                System.out.println("buffer size: " + buffer.length + " bufferLength: " + bufferLength.get() + " left: " + left() + " avail: " + available);
                throw e;
            }

            if (n >= 0) {
                bufferLength.addAndGet(n);
            } else {
                throw new SocketException("Connection closed.");
            }
        } finally {
            fillLock.unlock();
        }
    }

    /**
     * Returns true if there is another message in the buffer.
     *
     * @return true if there is another message in the buffer.
     */
    public boolean hasNext() {

        if (socket.isClosed())
            return false;

        try {
            fill(false);
            synchronized (bufferLock) { //So the mark and buffer pos aren't changed
                int mark = bufferPos;
                if (next0() != null) {
                    bufferPos = mark;
                    return true;
                }
                return false;
            }
        } catch (IOException e) {
            //Close socket and call disconnect callback.
            if (disconnectCallback != null) {
                disconnectCallback.run();
            }
            try {
                socket.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            return false;
        }
    }

    /**
     * Returns the next GravSerializer in the stream.
     *
     * @param blocking Whether to block until a GravSerializer is available.
     * @return The next GravSerializer in the stream.
     */
    public GravSerializer next(boolean blocking) {

        if (socket.isClosed())
            return null;

        try {

            if (blocking) {
                synchronized (blockingNextLock) { //Enforces first come first serve instead of just whoever gets it gets it
                    GravSerializer out;

                    while ((out = next0()) == null) {
                        fill(true); //Fill the buffer
                    }

                    try {
                        return out;
                    } catch (IllegalStateException e) {
                        throw new IllegalStateException("Could not deserialize into meta!");
                    }
                }
            } else {
                GravSerializer m;
                fill(false);
                if ((m = next0()) != null) {
                    return m;
                }
                return null;
            }
        } catch (IOException e) {
            //Close socket and call disconnect.
            if (disconnectCallback != null) {
                disconnectCallback.run();
            }
            try {
                socket.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            return null;
        }
    }

    /**
     * Gets the next message, or blocks until one is received
     */
    public GravSerializer next() {
        return next(true);
    }

    /**
     * Sends a packet.
     *
     * @param serializer The data to send.
     */
    public void send(GravSerializer serializer) {

        if (socket.isClosed())
            return;

        try {
            byte[] toSend = serializer.toByteArray();

            if (compressionEnabled) toSend = StandardCompressor.instance.compress(toSend);


            synchronized (bufferLock) {
                //This must be synchronized because it's an updated cipher. Things CANNOT be out of order.
                if (encryptionProvider != null) {
                    toSend = encryptionProvider.encrypt(toSend); //THIS MUST BE SYNCHRONIZED
                }
                GravSerializer serializer1 = new GravSerializer();
                serializer1.writeInt(toSend.length);
                socket.getOutputStream().write(serializer1.toByteArray());
                socket.getOutputStream().write(toSend);
                socket.getOutputStream().flush();
            }
        } catch (IOException e) {
            //Disconnect.
            if (disconnectCallback != null) {
                disconnectCallback.run();
            }
            try {
                socket.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }

        }
    }

    @Override
    public void close() throws Exception {
        socket.close();
    }

    public boolean isClosed() {
        return socket.isClosed();
    }
}