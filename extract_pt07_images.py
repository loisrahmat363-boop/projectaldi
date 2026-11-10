import os, zlib, re
from PIL import Image

scratch_dir = r"C:\Users\Aldi\AppData\Local\Google\AndroidStudio2026.1.4\projects\projectaldi.96eff799\.artifacts\56ce97d6-ad28-432f-af3e-27a0888a371d\scratch"
pdf_path = r"C:\Users\Aldi\Downloads\PT07.pdf"

with open(pdf_path, 'rb') as f:
    data = f.read()

objects = re.findall(b'(\d+\s+\d+\s+obj.*?endobj)', data, re.DOTALL)
img_count = 0
for obj in objects:
    if b'/Subtype /Image' in obj or b'/Subtype/Image' in obj:
        w_match = re.search(b'/Width\s+(\d+)', obj)
        h_match = re.search(b'/Height\s+(\d+)', obj)
        stream_match = re.search(b'stream\r?\n(.*?)endstream', obj, re.DOTALL)
        if w_match and h_match and stream_match:
            w = int(w_match.group(1))
            h = int(h_match.group(1))
            stream_data = stream_match.group(1).strip()
            try:
                if b'/FlateDecode' in obj:
                    raw_data = zlib.decompress(stream_data)
                else:
                    raw_data = stream_data

                if b'/DeviceRGB' in obj:
                    mode = 'RGB'
                elif b'/DeviceGray' in obj:
                    mode = 'L'
                else:
                    mode = 'RGB'

                img = Image.frombytes(mode, (w, h), raw_data)
                img_count += 1
                out_file = os.path.join(scratch_dir, f'pt07_page_{img_count}.png')
                img.save(out_file)
                print(f"Saved PT07 image {img_count}: {out_file} ({w}x{h})")
            except Exception as e:
                print(f"Failed to extract image ({w}x{h}): {e}")
print(f"Total extracted PT07 images: {img_count}")
