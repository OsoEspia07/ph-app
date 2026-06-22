import { useLocation } from 'react-router-dom';

const titles = {
  '/': 'Dashboard',
  '/apartamentos': 'Apartamentos',
  '/residentes': 'Residentes',
  '/cuotas': 'Cuotas',
  '/pqrs': 'PQRS',
  '/servicios-publicos': 'Servicios Públicos',
  '/facturas': 'Facturas',
  '/pagos-email': 'Auditoría de Pagos',
};

export default function Header() {
  const { pathname } = useLocation();
  const title = titles[pathname] ?? 'Prados del Country';

  return (
    <header className="fixed top-0 left-64 right-0 h-16 bg-white border-b border-gray-100 flex items-center justify-between px-8 z-40">
      <div className="flex items-center space-x-3">
        <h1 className="text-xl font-bold font-elegant text-prados-dark tracking-tight">
          {title}
        </h1>
      </div>
      
      <div className="flex items-center space-x-4">
        <div className="flex items-center space-x-2 px-3 py-1.5 bg-gray-50 rounded-full border border-gray-100 text-xs font-medium text-prados-gray">
          <div className="w-2 h-2 bg-green-500 rounded-full animate-pulse"></div>
          <span>Sistema Activo</span>
        </div>
      </div>
    </header>
  );
}
