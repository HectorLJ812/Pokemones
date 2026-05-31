const express = require('express');
const db      = require('./db');

const app = express();
app.use(express.json());

//GET
app.get('/pokemones', (req, res) => {
  db.query('SELECT * FROM pokemones', (err, results) => {
    if (err) return res.status(500).json({ error: err.message });
    res.json(results);
  });
});

// GET - ID
app.get('/pokemones/:id', (req, res) => {
  db.query(
    'SELECT * FROM pokemones WHERE id = ?',
    [req.params.id],
    (err, results) => {
      if (err) return res.status(500).json({ error: err.message });
      if (results.length === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json(results[0]);
    }
  );
});

// POST 
app.post('/pokemones', (req, res) => {
  const { nombre, elemento } = req.body;
  db.query(
    'INSERT INTO pokemones (nombre, elemento) VALUES (?, ?)',
    [nombre, elemento],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      res.status(201).json({ mensaje: 'Persona creada', id: result.insertId });
    }
  );
});

// PUT 
app.put('/pokemones/:id', (req, res) => {
  const { nombre, elemento, obtenida } = req.body;
  db.query(
    'UPDATE pokemones SET nombre = ?, elemento = ?, obtenida = ? WHERE id = ?',
    [nombre, elemento, obtenida, req.params.id],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      if (result.affectedRows === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json({ mensaje: 'Persona actualizada' });
    }
  );
});

// DELETE 
app.delete('/pokemones/:id', (req, res) => {
  db.query(
    'DELETE FROM pokemones WHERE id = ?',
    [req.params.id],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      if (result.affectedRows === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json({ mensaje: 'Persona eliminada' });
    }
  );
});

const PORT = 3000;
app.listen(PORT, () => {
  console.log(`Servidor corriendo en http://localhost:${PORT}`);
});