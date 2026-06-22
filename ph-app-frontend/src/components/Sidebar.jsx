import { NavLink } from 'react-router-dom';
import { 
  LayoutDashboard, 
  Building2, 
  Users, 
  CreditCard, 
  MessageSquare, 
  Zap, 
  FileText,
  Mail
} from 'lucide-react';

export default function Sidebar() {
  const navItems = [
    { to: '/', icon: LayoutDashboard, label: 'Dashboard', end: true },
    { to: '/apartamentos', icon: Building2, label: 'Apartamentos' },
    { to: '/residentes', icon: Users, label: 'Residentes' },
    { to: '/cuotas', icon: CreditCard, label: 'Cuotas' },
    { to: '/pqrs', icon: MessageSquare, label: 'PQRS' },
    { to: '/servicios-publicos', icon: Zap, label: 'Servicios Públicos' },
    { to: '/facturas', icon: FileText, label: 'Facturas' },
  ];

  return (
    <aside className="fixed left-0 top-0 h-screen w-64 bg-white border-r border-gray-200 shadow-sm z-50 overflow-y-auto">
      {/* Logo Section */}
      <div className="p-6 border-b border-gray-100 mb-4">
        <div className="flex items-center space-x-3 mb-2">
          <div className="flex space-x-1">
            <div className="w-3 h-8 rounded-sm bg-prados-emerald"></div>
            <div className="w-3 h-8 rounded-sm bg-prados-teal"></div>
            <div className="w-3 h-8 rounded-sm bg-prados-lime"></div>
          </div>
          <div>
            <h1 className="text-xl font-bold font-elegant text-prados-dark leading-tight">Prados</h1>
            <p className="text-sm text-prados-gray -mt-1">del Country</p>
          </div>
        </div>
        <p className="text-[10px] uppercase tracking-wider text-prados-gray font-semibold">
          Gestión de Propiedad Horizontal
        </p>
      </div>

      {/* Navigation */}
      <nav className="px-4 space-y-1.5">
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            className={({ isActive }) => `
              flex items-center space-x-3 px-4 py-3 rounded-xl font-medium transition-all duration-200
              ${isActive 
                ? 'bg-prados-emerald text-white shadow-md shadow-emerald-900/10' 
                : 'text-prados-gray hover:bg-gray-50 hover:text-prados-dark'}
            `}
          >
            <item.icon size={20} />
            <span className="text-sm">{item.label}</span>
          </NavLink>
        ))}

        {/* AI Section */}
        <div className="pt-6">
          <p className="text-[10px] font-bold uppercase tracking-widest text-prados-gray mb-3 px-4">
            Auditoría & IA
          </p>
          <NavLink
            to="/pagos-email"
            className={({ isActive }) => `
              flex items-center space-x-3 px-4 py-3 rounded-xl font-medium transition-all duration-200
              ${isActive 
                ? 'bg-prados-emerald text-white shadow-md shadow-emerald-900/10' 
                : 'text-prados-gray hover:bg-gray-50 hover:text-prados-dark'}
            `}
          >
            <Mail size={20} />
            <span className="text-sm">Pagos por Email</span>
          </NavLink>
        </div>
      </nav>
    </aside>
  );
}
