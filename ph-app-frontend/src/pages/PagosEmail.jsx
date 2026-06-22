import { useEffect, useState } from 'react';
import { 
  Mail, 
  ShieldCheck, 
  ShieldAlert, 
  AlertCircle, 
  RefreshCw, 
  CheckCircle2, 
  Search, 
  ArrowUpRight,
  ExternalLink,
  Ban,
  Clock
} from 'lucide-react';
import { getPagosEmail, getPagosEmailStats } from '../services/api';

const RESULT_CONFIG = {
  'VALIDADO_AUTOMATICO': { color: 'bg-emerald-50 text-emerald-700 border-emerald-100', icon: ShieldCheck, label: 'Auditado OK' },
  'PENDIENTE_REVISION': { color: 'bg-amber-50 text-amber-700 border-amber-100', icon: Clock, label: 'Revisión Manual' },
  'ERROR': { color: 'bg-red-50 text-red-700 border-red-100', icon: ShieldAlert, label: 'Error de Lectura' },
  'IGNORADO': { color: 'bg-gray-100 text-gray-600 border-gray-200', icon: Ban, label: 'Descartado' },
};

const StatCard = ({ title, value, icon: Icon, colorClass }) => (
  <div className="card-prados p-6 flex items-center gap-4 border-b-4 hover:border-b-prados-teal transition-all">
    <div className={`w-12 h-12 rounded-2xl flex items-center justify-center ${colorClass}`}>
      <Icon size={24} />
    </div>
    <div>
      <p className="text-[10px] font-bold text-prados-gray uppercase tracking-widest leading-none mb-1">{title}</p>
      <p className="text-2xl font-bold text-prados-dark font-elegant leading-none">{value}</p>
    </div>
  </div>
);

export default function PagosEmail() {
  const [pagos, setPagos] = useState([]);
  const [stats, setStats] = useState({});
  const [cargando, setCargando] = useState(true);
  const [refrescando, setRefrescando] = useState(false);
  const [filtroResultado, setFiltroResultado] = useState('');

  const cargar = async () => {
    try {
      setCargando(true);
      const [dataPagos, dataStats] = await Promise.all([
        getPagosEmail(),
        getPagosEmailStats(),
      ]);
      setPagos(dataPagos || []);
      setStats(dataStats || {});
    } catch (error) {
      console.error('Error cargando pagos:', error);
      setPagos([]);
    } finally {
      setCargando(false);
    }
  };

  const refrescar = async () => {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  };

  useEffect(() => {
    cargar();
  }, []);

  const filtrados = filtroResultado
    ? pagos.filter(p => p.resultado === filtroResultado)
    : pagos;

  return (
    <div className="space-y-8 animate-in fade-in duration-500">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-6">
        <div>
          <h2 className="text-3xl font-bold text-prados-dark font-elegant mb-2">Auditoría Gmail (IA)</h2>
          <p className="text-sm text-prados-gray max-w-md">
            Seguimiento de comprobantes procesados automáticamente desde la bandeja de entrada.
          </p>
        </div>
        <button 
          className="btn-prados-primary shadow-lg shadow-emerald-900/10 flex items-center gap-2"
          onClick={refrescar}
          disabled={refrescando}
        >
          <RefreshCw size={18} className={refrescando ? 'animate-spin' : ''} />
          {refrescando ? 'Sincronizando...' : 'Sincronizar Gmail'}
        </button>
      </div>

      {/* Stats Dashboard */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard title="Total Analizados" value={stats.procesados || 0} icon={Mail} colorClass="bg-gray-100 text-gray-600" />
        <StatCard title="Liquidados OK" value={stats.validados || 0} icon={ShieldCheck} colorClass="bg-emerald-100 text-emerald-700" />
        <StatCard title="En Espera" value={stats.pendienteRevision || 0} icon={Clock} colorClass="bg-amber-100 text-amber-700" />
        <StatCard title="Incidencias" value={stats.errores || 0} icon={AlertCircle} colorClass="bg-red-100 text-red-700" />
      </div>

      {/* Table Section */}
      <div className="card-prados overflow-hidden px-0 py-0 border-gray-200/60 shadow-xl">
        <div className="p-6 border-b border-gray-50 flex items-center justify-between bg-gray-50/30">
          <div className="flex items-center gap-4">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-prados-gray" size={16} />
              <select 
                value={filtroResultado} 
                onChange={(e) => setFiltroResultado(e.target.value)}
                className="pl-10 pr-4 py-2.5 bg-white border border-gray-200 rounded-xl text-xs font-bold focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none cursor-pointer hover:border-prados-teal transition-colors"
              >
                <option value="">Filtro: Ver todos</option>
                <option value="VALIDADO_AUTOMATICO">Billetes Validados</option>
                <option value="PENDIENTE_REVISION">Dudosos / Pendientes</option>
                <option value="ERROR">Errores de lectura</option>
                <option value="IGNORADO">Ignorados</option>
              </select>
            </div>
          </div>
          <span className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">
            {filtrados.length} Registros encontrados
          </span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-white border-b border-gray-100">
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Remitente / Asunto</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Extracción IA</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Estado Auditoría</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50 bg-white">
              {cargando ? (
                <tr><td colSpan={4} className="px-6 py-20 text-center text-prados-gray animate-pulse font-medium">Leyendo buzón de entrada...</td></tr>
              ) : filtrados.length === 0 ? (
                <tr><td colSpan={4} className="px-6 py-20 text-center text-prados-gray italic">No se encontraron movimientos registrados</td></tr>
              ) : (
                filtrados.map((pago, idx) => {
                  const result = RESULT_CONFIG[pago.resultado] || RESULT_CONFIG['IGNORADO'];
                  const StatusIcon = result.icon;
                  return (
                    <tr key={pago.gmailMessageId || idx} className="hover:bg-gray-50/50 transition-colors group">
                      <td className="px-6 py-4">
                        <div className="flex flex-col">
                          <span className="text-xs font-bold text-prados-dark truncate max-w-[200px]" title={pago.emailFrom}>{pago.emailFrom}</span>
                          <span className="text-[10px] text-prados-gray truncate max-w-[250px]">{pago.subject}</span>
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex flex-col gap-1">
                          <div className="flex items-center gap-2">
                            <span className="text-sm font-bold text-emerald-700">${parseFloat(pago.monto || 0).toLocaleString()}</span>
                            <span className="text-[10px] text-gray-400 font-mono tracking-tighter">REF: {pago.referencia || 'N/A'}</span>
                          </div>
                          <span className="text-[10px] font-semibold text-gray-400 flex items-center gap-1">
                             <Clock size={10} /> {pago.fechaPago || 'Sin fecha'}
                          </span>
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-bold border transition-all ${result.color}`}>
                          <StatusIcon size={12} />
                          {result.label}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-right">
                        {pago.detalleError && (
                          <button 
                            className="bg-red-50 text-red-600 p-2 rounded-lg hover:bg-red-100 transition-colors"
                            onClick={() => alert(`Error de procesamiento:\n${pago.detalleError}`)}
                          >
                            <AlertCircle size={16} />
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
