import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.LineEvent;
import java.util.ArrayList;
import java.util.List;


public class SoundManager {
    private Clip backgroundMusic;
    private String currentMusicPath;
    private boolean musicStarted = false;
    private String[] musicFiles = {"/background_music1.wav","/background_music2.wav","/background_music3.wav","/background_music4.wav"};
    private Clip heartbeatClip;
    private boolean heartbeatPlaying = false;
    public void playHoverSound() {
        try {
            InputStream audioSrc = getClass().getResourceAsStream("/hover.wav");
            if (audioSrc == null) return;
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            Clip sound = AudioSystem.getClip();
            sound.open(audioStream);
            sound.start();
        } catch (Exception e) {}
    }
    
    public void playMenuMusic() {
        try {
            InputStream audioSrc = getClass().getResourceAsStream("/background_music3.wav");
            if (audioSrc == null) {
                System.out.println("menu_music.wav not found!");
                return;
            }
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {
            System.out.println("Could not play menu music: " + e.getMessage());
        }
    }

    public void stopMenuMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.close();
        }
    }


    public void playRandomBackgroundMusic() {
        try {
            if (!musicStarted) {
                int randomIndex = (int)(Math.random() * musicFiles.length);
                currentMusicPath = musicFiles[randomIndex];
                musicStarted = true;
            }

            InputStream audioSrc = getClass().getResourceAsStream(currentMusicPath);
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);

            // Set volume to 30%
            FloatControl gainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(0.3) / Math.log(10.0) * 20.0);
            gainControl.setValue(dB);

            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {
            System.out.println("Could not play music: " + e.getMessage());
        }
    }


    private long pausePosition = 0;

    public void pauseBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            pausePosition = backgroundMusic.getMicrosecondPosition();
            backgroundMusic.stop();
        }
    }

    public void resumeBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.setMicrosecondPosition(pausePosition);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);  // Re-apply loop
            backgroundMusic.start();
        }
    }

    public void playImmediateSound(String soundFile) {
        try {
            InputStream audioSrc = getClass().getResourceAsStream(soundFile);
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            Clip sound = AudioSystem.getClip();
            sound.open(audioStream);
            sound.start();
            sound.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    sound.close();
                }
            });
        } catch (Exception e) {
            System.out.println("Error playing immediate sound: " + soundFile);
        }
    }
    
    private List<String> soundQueue = new ArrayList<>();
    private boolean isPlaying = false;

    public void playSound(String soundFile) {
        synchronized (soundQueue) {
            soundQueue.add(soundFile);
            if (!isPlaying) {
                playNextSound();
            }
        }
    }

    private void playNextSound() {
        synchronized (soundQueue) {
            if (soundQueue.isEmpty()) {
                isPlaying = false;
                return;
            }
            isPlaying = true;
            String soundFile = soundQueue.remove(0);

            try {
                InputStream audioSrc = getClass().getResourceAsStream(soundFile);
                InputStream bufferedIn = new BufferedInputStream(audioSrc);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
                Clip sound = AudioSystem.getClip();
                sound.open(audioStream);

                // When sound finishes, play next in queue
                sound.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        sound.close();
                        playNextSound();
                    }
                });

                sound.start();
            } catch (Exception e) {
                System.out.println("Error playing sound: " + soundFile);
                playNextSound(); // Skip to next if error
            }
        }
    }

    public void clearSoundQueue() {
        synchronized (soundQueue) {
            soundQueue.clear();
            isPlaying = false;
        }
    }

    public void playRandomSound(String... soundFiles) {
        int randomIndex = (int)(Math.random() * soundFiles.length);
        playSound(soundFiles[randomIndex]);
    }

    public void changeToWinningMusic() {
        try {
            if (backgroundMusic != null) {
                backgroundMusic.stop();
                backgroundMusic.close();
            }

            InputStream audioSrc = getClass().getResourceAsStream("/winningmusic.wav");
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {}
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.close();
        }

    }

    public void playLossMusic() {
        try {
            if (backgroundMusic != null) {
                backgroundMusic.stop();
                backgroundMusic.close();
            }

            InputStream audioSrc = getClass().getResourceAsStream("/lossMusic.wav");
            if (audioSrc == null) {
                System.out.println("lossMusic.wav not found!");
                return;
            }

            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {
            System.out.println("Could not play loss music: " + e.getMessage());
        }
    }

    public void playDangerMusic() {
        try {
            if (backgroundMusic != null) {
                backgroundMusic.stop();
                backgroundMusic.close();
            }

            // Randomly choose between two danger music files
            String[] dangerMusicFiles = {"/stand_menacing2.wav","stand_menacing.wav","stand_menacing3.wav"};
            int randomIndex = (int)(Math.random() * dangerMusicFiles.length);
            String selectedMusic = dangerMusicFiles[randomIndex];

            InputStream audioSrc = getClass().getResourceAsStream(selectedMusic);
            if (audioSrc == null) {
                System.out.println("Music not found: " + selectedMusic);
                return;
            }

            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {
            System.out.println("Error playing danger music: " + e.getMessage());
        }
    }

    public void playNormalMusic() {
        stopBackgroundMusic(); // Reuse existing method

        try {
            InputStream audioSrc = getClass().getResourceAsStream("/normal_music.wav");
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
        } catch (Exception e) {}
    }

    private boolean isPressurePlaying = false;

    public void playPressureMusic() {
        if (isPressurePlaying) return;
        isPressurePlaying = true;

        stopBackgroundMusic(); // Reuse existing method

        try {
            InputStream audioSrc = getClass().getResourceAsStream("/pressure_music.wav");
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            backgroundMusic.start(); // Play once

            backgroundMusic.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    isPressurePlaying = false;
                    playNormalMusic();
                }
            });
        } catch (Exception e) {
            isPressurePlaying = false;
        }
    }

    public void stopHeartbeat() {
        if (heartbeatClip != null && heartbeatClip.isRunning()) {
            heartbeatClip.stop();
            heartbeatClip.close();
            heartbeatClip = null;
        }
    }







}