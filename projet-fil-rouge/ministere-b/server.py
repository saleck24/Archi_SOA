import json
from http.server import BaseHTTPRequestHandler, HTTPServer

ELIGIBILITES = {
    "SOC-001": {"ref": "SOC-001", "eligible": True, "categorie": "BOURSES_PRIORITAIRE"},
    "SOC-002": {"ref": "SOC-002", "eligible": False, "categorie": "NON_ADMISSIBLE"},
    "SOC-003": {"ref": "SOC-003", "eligible": True, "categorie": "BOURSES_STANDARD"},
}


class MinistereBHandler(BaseHTTPRequestHandler):
    def _send_json(self, status, payload):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path == "/api/v1/eligibilites":
            self._send_json(200, list(ELIGIBILITES.values()))
        elif self.path.startswith("/api/v1/eligibilites/"):
            ref = self.path.split("/api/v1/eligibilites/", 1)[1]
            if ref in ELIGIBILITES:
                self._send_json(200, ELIGIBILITES[ref])
            else:
                self._send_json(404, {"erreur": "Reference sociale inconnue", "ref": ref})
        else:
            self._send_json(404, {"erreur": "Ressource introuvable"})


if __name__ == "__main__":
    server = HTTPServer(("127.0.0.1", 8081), MinistereBHandler)
    print("Ministere B (Affaires sociales) demarre sur http://127.0.0.1:8081", flush=True)
    server.serve_forever()
