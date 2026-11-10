import pypdf

pdf_path = r"C:\Users\Aldi\Downloads\PT07.pdf"
out_path = r"C:\Users\Aldi\AndroidStudioProjects\projectaldi\pt07_text.txt"

reader = pypdf.PdfReader(pdf_path)
text = []
for i, page in enumerate(reader.pages):
    text.append(f"=== PAGE {i+1} ===\n" + page.extract_text())

with open(out_path, "w", encoding="utf-8") as f:
    f.write("\n".join(text))
print("Extracted pages:", len(reader.pages))
