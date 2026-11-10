for pkg in ['fitz', 'pypdf', 'pdfplumber', 'pypdf2', 'pdf2image']:
    try:
        __import__(pkg)
        print(pkg, "is available")
    except ImportError:
        print(pkg, "NOT available")
