const express = require("express");
const cors = require("cors");
const mercadopago = require("mercadopago");

const app = express();

// Middlewares
app.use(cors());
app.use(express.json());

// Configurar Mercado Pago
mercadopago.configure({
    access_token: "TEST-4977807699298966-103009-53429dda9310ad450016dfe0c22aa3d0-242962170"
});

// Ruta POST correcta
app.post("/create_preference", async (req, res) => {
    try {
        console.log("BODY RECIBIDO:", req.body);

        if (!req.body.items || req.body.items.length === 0) {
            return res.status(400).json({ error: "items needed" });
        }

        const preference = {
            items: req.body.items,
            back_urls: {
                success: "https://google.com",
                failure: "https://google.com",
                pending: "https://google.com"
            },
            auto_return: "approved"
        };

        const result = await mercadopago.preferences.create(preference);

        console.log("PREFERENCE CREADA:", result.body.id);

        res.json({ id: result.body.id });

    } catch (err) {
        console.error("ERROR AL CREAR PREFERENCIA:", err);
        res.status(500).json({ error: "Error creando preferencia" });
    }
});

// iniciar servidor
app.listen(3000, "0.0.0.0", () => {
    console.log("Backend escuchando en http://0.0.0.0:3000");
});
