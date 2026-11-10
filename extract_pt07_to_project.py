import zlib, re

pdf_path = r"C:\Users\Aldi\Downloads\PT07.pdf"
out_path = r"C:\Users\Aldi\AndroidStudioProjects\projectaldi\pt07_text.txt"

with open(pdf_path, 'rb') as f:
    data = f.read()

streams = re.findall(b'stream\r?\n(.*?)endstream', data, re.DOTALL)

with open(out_path, 'w', encoding='utf-8') as out:
    out.write(f"Total streams: {len(streams)}\n")
    for idx, s in enumerate(streams):
        try:
            decomp = zlib.decompress(s.strip())
            txt = []
            for match in re.finditer(b'\((.*?)\)\s*T[jd]', decomp, re.DOTALL):
                txt.append(match.group(1).decode('utf-8', errors='ignore'))
            for match in re.finditer(b'\[(.*?)\]\s*TJ', decomp, re.DOTALL):
                for sub in re.finditer(b'\((.*?)\)', match.group(1)):
                    txt.append(sub.group(1).decode('utf-8', errors='ignore'))
            if txt:
                out.write(f"--- Stream {idx+1} ---\n")
                out.write(" ".join(txt) + "\n")
        except Exception as e:
            pass
