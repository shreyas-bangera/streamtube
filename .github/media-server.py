"""Files for the emulator tests (screens-local.sh): ranged requests, and /dl/ slowed down like a phone's connection."""
import http.server, os, re, time
class H(http.server.BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"
    def do_GET(self):
        path = "media" + self.path.split("?")[0]
        if not os.path.isfile(path):
            self.send_response(404); self.send_header("Content-Length", "0"); self.end_headers(); return
        size = os.path.getsize(path); m = re.match(r"bytes=(\d+)-(\d*)", self.headers.get("Range", ""))
        a = int(m[1]) if m else 0; b = min(int(m[2]) if m and m[2] else size - 1, size - 1)
        if a >= size:
            self.send_response(416); self.send_header("Content-Length", "0"); self.end_headers(); return
        self.send_response(206 if m else 200)
        self.send_header("Content-Type", "video/mp4"); self.send_header("Accept-Ranges", "bytes")
        self.send_header("Content-Length", str(b - a + 1))
        if m: self.send_header("Content-Range", f"bytes {a}-{b}/{size}")
        self.end_headers()
        with open(path, "rb") as f:
            f.seek(a); left = b - a + 1
            while left > 0:
                data = f.read(min(left, 65536)); left -= len(data)
                try: self.wfile.write(data)
                except OSError: return
                if "/dl/" in path: time.sleep(65536 / 1.5e6)
http.server.ThreadingHTTPServer(("0.0.0.0", 8000), H).serve_forever()
