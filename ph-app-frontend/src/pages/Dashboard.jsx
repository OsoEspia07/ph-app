import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Building2,
  Home,
  CreditCard,
  Users,
  MessageSquare,
  Zap,
  FileText,
  TrendingUp,
  CheckCircle,
  Clock,
  Mail
} from 'lucide-react';
import {
  getApartamentosOcupados,
  getApartamentosDisponibles,
  getPQRS,
  getServiciosPublicos,
  getFacturas,
  getCuotas,
  getPagosEmailStats,
} from '../services/api';

const StatCard = ({ title, value, subtitle, icon: Icon, colorClass, trend }) => (
  <div className="card-prados group">
    <div className="flex items-start justify-between mb-4">
      <div className={`p-3 rounded-xl ${colorClass} text-white shadow-lg shadow-current/10 transition-transform group-hover:scale-110`}>
        <Icon size={24} />
      </div>
      {trend && (
        <div className={`flex items-center space-x-1 text-sm font-semibold ${trend.positive ? 'text-green-600' : 'text-red-600'}`}>
          <TrendingUp size={16} className={!trend.positive ? 'rotate-180' : ''} />
          <span>{trend.value}</span>
        </div>
      )}
    </div>
    <div>
      <h3 className="text-2xl font-bold text-prados-dark mb-1">{value}</h3>
      <p className="text-prados-gray font-medium text-xs uppercase tracking-wider">{title}</p>
      {subtitle && <p className="text-xs text-gray-400 mt-1">{subtitle}</p>}
    </div>
  </div>
);

export default function Dashboard() {
  const [stats, setStats] = useState({
    ocupados: 0,
    disponibles: 0,
    pqrs: 0,
    servicios: 0,
    facturas: 0,
    cuotas: 0,
    pagosValidados: 0,
    pagosPendiente: 0,
  });
  const [cargando, setCargando] = useState(true);

  useEffect(() => {
    Promise.all([
      getApartamentosOcupados(),
      getApartamentosDisponibles(),
      getPQRS(),
      getServiciosPublicos(),
      getFacturas(),
      getCuotas(),
      getPagosEmailStats(),
    ]).then(([ocupados, disponibles, pqrs, servicios, facturas, cuotas, pagosStats]) => {
      setStats({
        ocupados: ocupados.length,
        disponibles: disponibles.length,
        pqrs: pqrs.length,
        servicios: servicios.length,
        facturas: facturas.length,
        cuotas: cuotas.length,
        pagosValidados: pagosStats.validados || 0,
        pagosPendiente: pagosStats.pendienteRevision || 0,
      });
      setCargando(false);
    }).catch((error) => {
      console.error('Error cargando estadísticas:', error);
      setCargando(false);
    });
  }, []);

  if (cargando) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] text-prados-gray">
        <div className="w-12 h-12 border-4 border-gray-200 border-t-prados-teal rounded-full animate-spin mb-4"></div>
        <p className="font-medium">Cargando orquestación de datos...</p>
      </div>
    );
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-700">
      {/* Header Section */}
      <div className="mb-2">
        <h2 className="text-3xl font-bold text-prados-dark mb-2 font-elegant">Dashboard</h2>
        <p className="text-prados-gray font-medium">Resumen general del estado de Prados del Country</p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title="Apartamentos Ocupados"
          value={stats.ocupados}
          subtitle="unidades habitadas"
          icon={Building2}
          colorClass="bg-prados-emerald"
          trend={{ value: "+2 este mes", positive: true }}
        />
        <StatCard
          title="Apartamentos Disponibles"
          value={stats.disponibles}
          subtitle="listos para ocupar"
          icon={Home}
          colorClass="bg-prados-teal"
        />
        <StatCard
          title="Cuotas Registradas"
          value={stats.cuotas}
          subtitle="pendientes por revisar"
          icon={CreditCard}
          colorClass="bg-prados-lime"
          trend={{ value: "+5 hoy", positive: true }}
        />
        <StatCard
          title="Residentes"
          value="—"
          subtitle="personas registradas"
          icon={Users}
          colorClass="bg-prados-emerald"
        />
      </div>

      {/* Complex Info Section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Solicitudes & Servicios */}
        <div className="card-prados">
          <div className="flex items-center justify-between mb-8">
            <h2 className="text-xl font-bold text-prados-dark font-elegant">Solicitudes & Servicios</h2>
            <Link to="/pqrs" className="text-sm font-bold text-prados-teal hover:underline decoration-2 underline-offset-4">
              Ver todas
            </Link>
          </div>
          <div className="grid grid-cols-3 gap-4">
            <div className="text-center p-5 bg-gray-50 rounded-2xl border border-gray-100 transition-colors hover:bg-emerald-50/50 group">
              <div className="text-3xl font-bold text-prados-emerald mb-1 group-hover:scale-110 transition-transform">{stats.pqrs}</div>
              <div className="text-[10px] font-bold text-prados-gray uppercase tracking-widest leading-tight">PQRS Totales</div>
            </div>
            <div className="text-center p-5 bg-gray-50 rounded-2xl border border-gray-100 transition-colors hover:bg-teal-50/50 group">
              <div className="text-3xl font-bold text-prados-teal mb-1 group-hover:scale-110 transition-transform">{stats.servicios}</div>
              <div className="text-[10px] font-bold text-prados-gray uppercase tracking-widest leading-tight">Servicios Públicos</div>
            </div>
            <div className="text-center p-5 bg-gray-50 rounded-2xl border border-gray-100 transition-colors hover:bg-lime-50/50 group">
              <div className="text-3xl font-bold text-prados-lime mb-1 group-hover:scale-110 transition-transform">{stats.facturas}</div>
              <div className="text-[10px] font-bold text-prados-gray uppercase tracking-widest leading-tight">Facturas</div>
            </div>
          </div>
        </div>

        {/* Auditoría IA */}
        <div className="card-prados overflow-hidden relative">
          <div className="flex items-center justify-between mb-8">
            <h2 className="text-xl font-bold text-prados-dark font-elegant">Auditoría & IA</h2>
            <button className="px-5 py-2 bg-prados-emerald text-white rounded-xl text-sm font-bold shadow-lg shadow-emerald-900/20 hover:scale-105 active:scale-95 transition-all">
              Actualizar
            </button>
          </div>
          <div className="grid grid-cols-2 gap-4 mb-6">
            <div className="text-center p-5 bg-green-50/50 rounded-2xl border border-green-100">
              <CheckCircle className="mx-auto mb-3 text-green-600" size={28} />
              <div className="text-2xl font-bold text-green-700">{stats.pagosValidados}</div>
              <div className="text-[10px] text-green-600 font-bold uppercase tracking-wider">Pagos Validados</div>
            </div>
            <div className="text-center p-5 bg-yellow-50/50 rounded-2xl border border-yellow-100">
              <Clock className="mx-auto mb-3 text-yellow-600" size={28} />
              <div className="text-2xl font-bold text-yellow-700">{stats.pagosPendiente}</div>
              <div className="text-[10px] text-yellow-600 font-bold uppercase tracking-wider">Pendiente Revisión</div>
            </div>
          </div>
          <div className="p-5 rounded-2xl text-white bg-gradient-to-r from-prados-emerald to-prados-teal shadow-xl shadow-teal-900/10">
            <div className="flex items-center space-x-4">
              <div className="p-3 bg-white/20 rounded-xl backdrop-blur-sm">
                <Mail size={24} />
              </div>
              <div>
                <div className="font-bold">Procesamiento IA Activo</div>
                <div className="text-xs opacity-90 font-medium">Sincronizado con Gmail hace 12 min</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
