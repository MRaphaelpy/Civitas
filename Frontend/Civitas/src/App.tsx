import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import Ocorrencias from './pages/Ocorrencias';
import MapaOcorrencias from './pages/MapaOcorrencias';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<Dashboard />} />
          <Route path="ocorrencias" element={<Ocorrencias />} />
          <Route path="mapa" element={<MapaOcorrencias />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
