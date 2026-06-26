import javax.sound.sampled.*;

public class SoundManager {
    private static boolean soundEnabled = true;

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }

    public static void playTone(int frequency, int durationMs, double volume) {
        if (!soundEnabled) return;
        new Thread(() -> {
            try {
                int sampleRate = 8000;
                int numSamples = durationMs * sampleRate / 1000;
                byte[] buf = new byte[numSamples];
                for (int i = 0; i < buf.length; i++) {
                    double angle = (double) i / (sampleRate / frequency) * 2.0 * Math.PI;
                    double percent = (double) i / buf.length;
                    double envelope = 1.0 - percent; // simple linear decay
                    buf[i] = (byte) (Math.sin(angle) * 127.0 * volume * envelope);
                }
                AudioFormat format = new AudioFormat((float)sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(format);
                sdl.open(format);
                sdl.start();
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception e) {
                // Fail silently if audio device is unavailable/busy
            }
        }).start();
    }

    public static void playEatSound() {
        if (!soundEnabled) return;
        new Thread(() -> {
            try {
                int sampleRate = 16000;
                int durationMs = 180;
                int numSamples = durationMs * sampleRate / 1000;
                byte[] buf = new byte[numSamples];
                for (int i = 0; i < numSamples; i++) {
                    double percent = (double) i / numSamples;
                    // rising pitch sweep from 520Hz to 1040Hz (C5 to C6)
                    double freq = 520.0 + 520.0 * percent;
                    double angle = (2.0 * Math.PI * freq * i) / sampleRate;
                    double envelope = Math.pow(1.0 - percent, 1.5); // curved decay
                    buf[i] = (byte) (Math.sin(angle) * 127.0 * 0.4 * envelope);
                }
                AudioFormat format = new AudioFormat((float)sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(format);
                sdl.open(format);
                sdl.start();
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception e) {
                // Fail silently
            }
        }).start();
    }

    public static void playGameOverSound() {
        if (!soundEnabled) return;
        new Thread(() -> {
            try {
                int sampleRate = 16000;
                int durationMs = 700;
                int numSamples = durationMs * sampleRate / 1000;
                byte[] buf = new byte[numSamples];
                for (int i = 0; i < numSamples; i++) {
                    double percent = (double) i / numSamples;
                    // falling pitch sweep from 350Hz down to 80Hz
                    double freq = 350.0 - 270.0 * percent;
                    double angle = (2.0 * Math.PI * freq * i) / sampleRate;
                    double envelope = 1.0 - percent;
                    // adding harmonics to make it sound buzzier and more disappointing
                    double sine = Math.sin(angle);
                    double square = Math.signum(sine);
                    double mixed = (sine + 0.4 * square) / 1.4;
                    buf[i] = (byte) (mixed * 127.0 * 0.45 * envelope);
                }
                AudioFormat format = new AudioFormat((float)sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(format);
                sdl.open(format);
                sdl.start();
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception e) {
                // Fail silently
            }
        }).start();
    }

    public static void playClickSound() {
        playTone(660, 60, 0.2);
    }
}
