import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import Dashboard from './pages/Dashboard';
import Apartamentos from './pages/Apartamentos';
import Residentes from './pages/Residentes';
import PQRS from './pages/PQRS';
import ServiciosPublicos from './pages/ServiciosPublicos';
import Facturas from './pages/Facturas';
import Cuotas from './pages/Cuotas';
import PagosEmail from './pages/PagosEmail';

export default function App() {
  return (
    <BrowserRouter>
      <div className="min-h-screen bg-gray-50 flex">
        <Sidebar />
        <main className="flex-1 ml-64 pt-16 min-h-screen">
          <Header />
          <div className="p-8">
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/apartamentos" element={<Apartamentos />} />
              <Route path="/residentes" element={<Residentes />} />
              <Route path="/pqrs" element={<PQRS />} />
              <Route path="/servicios-publicos" element={<ServiciosPublicos />} />
              <Route path="/facturas" element={<Facturas />} />
              <Route path="/cuotas" element={<Cuotas />} />
              <Route path="/pagos-email" element={<PagosEmail />} />
            </Routes>
          </div>
        </main>
      </div>
    </BrowserRouter>
  );
}
