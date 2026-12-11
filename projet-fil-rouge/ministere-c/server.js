const http = require("http");

const engagements = new Map();
let compteur = 1;

function sendJson(res, status, payload, headers = {}) {
  const body = JSON.stringify(payload);
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body),
    ...headers,
  });
  res.end(body);
}

const server = http.createServer((req, res) => {
  if (req.method === "POST" && req.url === "/api/v1/engagements") {
    let raw = "";
    req.on("data", (chunk) => (raw += chunk));
    req.on("end", () => {
      try {
        const data = JSON.parse(raw || "{}");
        if (!data.refDossier || typeof data.montantMRU !== "number" || data.montantMRU <= 0) {
          return sendJson(res, 400, { erreur: "refDossier et montantMRU (>0) obligatoires" });
        }
        const id = `ENG-${String(compteur++).padStart(3, "0")}`;
        const engagement = {
          id,
          refDossier: data.refDossier,
          montantMRU: data.montantMRU,
          statut: "ENGAGE",
        };
        engagements.set(id, engagement);
        console.log(`[Ministere C] Engagement cree : ${id} pour ${data.refDossier}`);
        return sendJson(res, 201, engagement, { Location: `/api/v1/engagements/${id}` });
      } catch {
        return sendJson(res, 400, { erreur: "JSON invalide" });
      }
    });
  } else if (req.method === "GET" && req.url.startsWith("/api/v1/engagements/")) {
    const id = req.url.slice("/api/v1/engagements/".length);
    if (engagements.has(id)) {
      return sendJson(res, 200, engagements.get(id));
    }
    return sendJson(res, 404, { erreur: "Engagement introuvable", id });
  } else {
    return sendJson(res, 404, { erreur: "Ressource introuvable" });
  }
});

server.listen(8082, "127.0.0.1", () => {
  console.log("Ministere C (Finances) demarre sur http://127.0.0.1:8082");
});
