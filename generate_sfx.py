import wave
import struct
import math
import random
import os

SAMPLE_RATE = 44100

def write_wav(filename, samples):
    with wave.open(filename, 'w') as wav_file:
        wav_file.setnchannels(1) # mono
        wav_file.setsampwidth(2) # 16-bit
        wav_file.setframerate(SAMPLE_RATE)
        
        # Clip and pack
        packed_data = bytearray()
        for s in samples:
            val = int(max(-32767, min(32767, s * 32767.0)))
            packed_data.extend(struct.pack('<h', val))
        wav_file.writeframes(packed_data)
    print(f"Generated {filename} ({len(samples)} samples, {len(samples)/SAMPLE_RATE:.2f}s)")

out_dir = r"C:\Users\Thushar\.gemini\antigravity\scratch\UltraLudo\app\src\main\res\raw"
os.makedirs(out_dir, exist_ok=True)

# 1. SFX Button Click (Crisp 25ms glass/wood tick)
def gen_button_click():
    duration = 0.025
    total_samples = int(SAMPLE_RATE * duration)
    samples = []
    freq = 2400.0
    for i in range(total_samples):
        t = i / SAMPLE_RATE
        env = math.exp(-t * 220)
        s = math.sin(2 * math.pi * freq * t) * env * 0.7
        samples.append(s)
    return samples

# 2. SFX Token Hop (Warm marimba/pop 100ms)
def gen_token_hop():
    duration = 0.10
    total_samples = int(SAMPLE_RATE * duration)
    samples = []
    for i in range(total_samples):
        t = i / SAMPLE_RATE
        freq = 587.0 * (1.0 - 0.2 * (t / duration)) # subtle pitch bend down
        env = math.exp(-t * 45)
        # Fundamental + gentle second harmonic
        s = (0.75 * math.sin(2 * math.pi * freq * t) + 0.25 * math.sin(2 * math.pi * freq * 2 * t)) * env * 0.85
        samples.append(s)
    return samples

# 3. SFX Dice Roll (Tumbling dice rattle across 480ms)
def gen_dice_roll():
    duration = 0.48
    total_samples = int(SAMPLE_RATE * duration)
    samples = [0.0] * total_samples
    tap_times = [0.03, 0.09, 0.16, 0.24, 0.32, 0.39, 0.44]
    
    for idx, tap in enumerate(tap_times):
        start_idx = int(tap * SAMPLE_RATE)
        tap_dur = 0.04
        tap_samples = int(tap_dur * SAMPLE_RATE)
        base_freq = 600.0 + (idx % 3) * 120.0
        for i in range(tap_samples):
            if start_idx + i < total_samples:
                t = i / SAMPLE_RATE
                env = math.exp(-t * 120) * (0.5 + 0.5 * (1.0 - tap / duration))
                noise = (random.random() * 2 - 1) * 0.25
                tone = math.sin(2 * math.pi * base_freq * t) * 0.75
                samples[start_idx + i] += (tone + noise) * env * 0.65
    return samples

# 4. SFX Token Capture (Punchy impact explosion / zap 320ms)
def gen_token_capture():
    duration = 0.32
    total_samples = int(SAMPLE_RATE * duration)
    samples = []
    for i in range(total_samples):
        t = i / SAMPLE_RATE
        # Low frequency thump
        thump_env = math.exp(-t * 25)
        thump = math.sin(2 * math.pi * 120.0 * (1.0 - t) * t) * thump_env * 0.8
        
        # Descending zap
        zap_freq = 900.0 - 650.0 * (t / duration)
        zap_env = math.exp(-t * 16)
        zap = math.sin(2 * math.pi * zap_freq * t) * zap_env * 0.5
        
        # Noise impact burst in first 40ms
        noise_env = math.exp(-t * 80)
        noise = (random.random() * 2 - 1) * noise_env * 0.4
        
        s = (thump + zap + noise) * 0.85
        samples.append(s)
    return samples

# 5. SFX Win Fanfare (Glorious C major chord arpeggio 1.2s)
def gen_win_fanfare():
    duration = 1.25
    total_samples = int(SAMPLE_RATE * duration)
    samples = [0.0] * total_samples
    notes = [
        (0.00, 523.25), # C5
        (0.18, 659.25), # E5
        (0.36, 783.99), # G5
        (0.54, 1046.50) # C6 high
    ]
    for start_t, freq in notes:
        start_idx = int(start_t * SAMPLE_RATE)
        note_dur = duration - start_t
        note_samples = int(note_dur * SAMPLE_RATE)
        for i in range(note_samples):
            if start_idx + i < total_samples:
                t = i / SAMPLE_RATE
                env = math.exp(-t * 3.5)
                # Rich organ/bell harmonic mix
                s = (0.6 * math.sin(2 * math.pi * freq * t) +
                     0.3 * math.sin(2 * math.pi * freq * 2 * t) +
                     0.1 * math.sin(2 * math.pi * freq * 3 * t)) * env * 0.5
                samples[start_idx + i] += s
    return samples

write_wav(os.path.join(out_dir, "sfx_button_click.wav"), gen_button_click())
write_wav(os.path.join(out_dir, "sfx_token_hop.wav"), gen_token_hop())
write_wav(os.path.join(out_dir, "sfx_dice_roll.wav"), gen_dice_roll())
write_wav(os.path.join(out_dir, "sfx_token_capture.wav"), gen_token_capture())
write_wav(os.path.join(out_dir, "sfx_win_fanfare.wav"), gen_win_fanfare())
print("All audio files generated successfully!")
