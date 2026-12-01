package socketed.client.gui;

import socketed.common.container.SocketingLogic;

public class SocketCircuit {

    private static final int[][] COLORS = {{0x37, 0x89, 0xC6}, {0x53, 0xAA, 0xFF}, {0x5A, 0xD2, 0xED}};
    private static final int[] SHADOW_COLOR = {0x51, 0x6B, 0x7E};
    private static final double PULSE_TICKS = 40.0D;
    private static final double POLYGON_INSET = 4.0D;
    private static final double CIRCLE_OUTSET = 4.0D;

    public interface PixelConsumer {
        /**
         * A single pixel, offset from the center of the circuit
         */
        void accept(int xOffset, int yOffset, int red, int green, int blue);
    }

    /**
     * Generates the pixels of the circuit connecting the sockets, shadows first so the circuit draws over them
     * @param time world time in ticks including partial ticks, used to animate the color pulse
     */
    public static void generate(int socketCount, double time, PixelConsumer consumer) {
        generate(socketCount, time, true, consumer);
        generate(socketCount, time, false, consumer);
    }

    private static void generate(int socketCount, double time, boolean shadow, PixelConsumer consumer) {
        double radius = SocketingLogic.RADIUS;
        double angleIncr = 2.0D * Math.PI / Math.max(1, socketCount);
        double circleRadius = radius + CIRCLE_OUTSET;
        int circleSteps = (int)Math.ceil(2.0D * Math.PI * circleRadius * 2.0D);

        for(int step = 0; step < circleSteps; step++) {
            double angle = 2.0D * Math.PI * step / circleSteps;
            pixel((int)Math.round(circleRadius * Math.sin(angle)), (int)Math.round(-circleRadius * Math.cos(angle)), shadow, time, consumer);
        }
        for(int socketIndex = 0; socketIndex < socketCount; socketIndex++) {
            int xEnd = (int)(radius * Math.sin(socketIndex * angleIncr));
            int yEnd = -(int)(radius * Math.cos(socketIndex * angleIncr));
            line(0, 0, xEnd, yEnd, shadow, time, consumer);
            if(socketCount >= 3) {
                double polygonRadius = radius - POLYGON_INSET;
                int xCorner = (int)(polygonRadius * Math.sin(socketIndex * angleIncr));
                int yCorner = -(int)(polygonRadius * Math.cos(socketIndex * angleIncr));
                int xNext = (int)(polygonRadius * Math.sin((socketIndex + 1) * angleIncr));
                int yNext = -(int)(polygonRadius * Math.cos((socketIndex + 1) * angleIncr));
                line(xCorner, yCorner, xNext, yNext, shadow, time, consumer);
            }
        }
    }

    private static void line(int xStart, int yStart, int xEnd, int yEnd, boolean shadow, double time, PixelConsumer consumer) {
        int steps = Math.max(1, Math.max(Math.abs(xEnd - xStart), Math.abs(yEnd - yStart)));
        for(int step = 0; step <= steps; step++) {
            int x = xStart + (int)Math.round((double)(xEnd - xStart) * step / steps);
            int y = yStart + (int)Math.round((double)(yEnd - yStart) * step / steps);
            pixel(x, y, shadow, time, consumer);
        }
    }

    private static void pixel(int xOffset, int yOffset, boolean shadow, double time, PixelConsumer consumer) {
        if(shadow) {
            emit(xOffset, yOffset + 1, SHADOW_COLOR, consumer);
            emit(xOffset + 1, yOffset + 1, SHADOW_COLOR, consumer);
            return;
        }
        double distance = Math.sqrt(xOffset * xOffset + yOffset * yOffset);
        double phase = 2.0D * Math.PI * (time / PULSE_TICKS - distance / SocketingLogic.RADIUS);
        double position = (0.5D + 0.5D * Math.sin(phase)) * (COLORS.length - 1);
        int index = Math.min((int)position, COLORS.length - 2);
        double blend = position - index;
        int[] color = new int[3];
        for(int i = 0; i < 3; i++) {
            color[i] = (int)(COLORS[index][i] + (COLORS[index + 1][i] - COLORS[index][i]) * blend);
        }
        emit(xOffset, yOffset, color, consumer);
    }

    private static void emit(int xOffset, int yOffset, int[] color, PixelConsumer consumer) {
        //Leave the center slot clear
        if(xOffset >= -9 && xOffset <= 8 && yOffset >= -9 && yOffset <= 8) return;
        consumer.accept(xOffset, yOffset, color[0], color[1], color[2]);
    }
}