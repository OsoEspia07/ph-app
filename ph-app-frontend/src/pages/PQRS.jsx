import { useEffect, useState } from 'react';
import { 
  MessageSquare, 
  Clock, 
  CheckCircle2, 
  AlertCircle, 
  Filter, 
  RefreshCw, 
  Eye, 
  ArrowRight,
  ShieldAlert,
  Wrench,
  Users,
  FileText
} from 'lucide-react';
import { getPQRS, updatePQRS } from '../services/api';

const StatusBadge = ({ estado }) => {
  const configs = {
    PENDIENTE: { color: 'bg-amber-50 text-amber-700 border-amber-100', icon: Clock },
    EN_PROCESO: { color: 'bg-blue-50 text-blue-700 border-blue-100', icon: RefreshCw },
    RESUELTA: { color: 'bg-emerald-50 text-emerald-700 border-emerald-100', icon: CheckCircle2 },
    CERRADA: { color: 'bg-gray-100 text-gray-600 border-gray-200', icon: ShieldAlert },
  };
  const config = configs[estado] || configs.PENDIENTE;
  const Icon = config.icon;

  return (
    <span className={`flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-bold border ${config.color} uppercase tracking-wider`}>
      <Icon size={12} className={estado === 'EN_PROCESO' ? 'animate-spin-slow' : ''} />
      {estado.replace('_', ' ')}
    </span>
  );
};

export default function PQRS() {
  const [pqrs, setPQRS] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [filtroEstado, setFiltroEstado] = useState('');
  const [filtroTipo, setFiltroTipo] = useState('');
  const [seleccionado, setSeleccionado] = useState(null);

  useEffect(() => {
    cargarPQRS();
  }, []);

  const cargarPQRS = async () => {
    try {
      setLoading(true);
      const datos = await getPQRS();
      const pqrsArray = Array.isArray(datos) ? datos : [];
      const pqrsOrdenado = pqrsArray.sort((a, b) => {
        const prioridadOrder = { ALTA: 3, MEDIA: 2, BAJA: 1 };
        const prioA = prioridadOrder[a.prioridad] || 0;
        const prioB = prioridadOrder[b.prioridad] || 0;
        if (prioA !== prioB) return prioB - prioA;
        return new Date(b.fechaCreacion) - new Date(a.fechaCreacion);
      });
      setPQRS(pqrsOrdenado);
      setError(null);
    } catch (err) {
      console.error('Error cargando PQRS:', err);
      setError('No se pudieron sincronizar las solicitudes');
    } finally {
      setLoading(false);
    }
  };

  const actualizarEstado = async (id, nuevoEstado) => {
    try {
      await updatePQRS(id, { estado: nuevoEstado });
      setPQRS(pqrs.map(p => p.casoId === id ? { ...p, estado: nuevoEstado } : p));
      if (seleccionado?.casoId === id) {
        setSeleccionado({ ...seleccionado, estado: nuevoEstado });
      }
    } catch (err) {
      console.error('Error actualizando estado:', err);
    }
  };

  const pqrsFiltradas = pqrs.filter(p => {
    if (filtroEstado && p.estado !== filtroEstado) return false;
    if (filtroTipo && p.tipo !== filtroTipo) return false;
    return true;
  });

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[50vh] text-prados-gray">
        <div className="w-10 h-10 border-g border-gray-200 border-t-prados-teal rounded-full animate-spin mb-4"></div>
        <p className="font-elegant font-bold text-lg animate-pulse">Sincronizando gestión...</p>
      </div>
    );
  }

  return (
    <div className="space-y-8 animate-in fade-in slide-in-from-bottom-4 duration-500">
      {/* Header & Stats */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-6">
        <div>
          <h2 className="text-3xl font-bold text-prados-dark font-elegant mb-2">Solicitudes PQRS</h2>
          <div className="flex items-center gap-4 text-xs font-bold uppercase tracking-widest text-prados-gray">
            <span>Total: <span className="text-prados-dark">{pqrs.length}</span></span>
            <span className="w-1.5 h-1.5 bg-gray-300 rounded-full"></span>
            <span>Pendientes: <span className="text-amber-600">{pqrs.filter(p => p.estado === 'PENDIENTE').length}</span></span>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <select 
            value={filtroTipo} 
            onChange={(e) => setFiltroTipo(e.target.value)}
            className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-medium focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none"
          >
            <option value="">Tipo: Todos</option>
            <option value="PETICION">Petición</option>
            <option value="QUEJA">Queja</option>
            <option value="RECLAMO">Reclamo</option>
            <option value="SUGERENCIA">Sugerencia</option>
          </select>
          <select 
            value={filtroEstado} 
            onChange={(e) => setFiltroEstado(e.target.value)}
            className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-medium focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none"
          >
            <option value="">Estado: Todos</option>
            <option value="PENDIENTE">Pediente</option>
            <option value="EN_PROCESO">En Proceso</option>
            <option value="RESUELTA">Resuelta</option>
          </select>
          <button onClick={cargarPQRS} className="p-2.5 text-prados-emerald bg-white border border-gray-200 rounded-xl hover:bg-gray-50 transition-colors shadow-sm">
            <RefreshCw size={18} />
          </button>
        </div>
      </div>

      {pqrsFiltradas.length === 0 ? (
        <div className="card-prados flex flex-col items-center justify-center py-20 text-prados-gray">
          <MessageSquare size={48} className="mb-4 opacity-20" />
          <p className="font-medium italic">No se encontraron registros activos</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {pqrsFiltradas.map(p => (
            <div 
              key={p.casoId} 
              className="card-prados group border-l-4 hover:border-l-prados-teal transition-all cursor-pointer"
              style={{ borderLeftColor: p.prioridad === 'ALTA' ? '#ef4444' : (p.prioridad === 'MEDIA' ? '#f59e0b' : '#10b981') }}
              onClick={() => setSeleccionado(p)}
            >
              <div className="flex justify-between items-start mb-4">
                <StatusBadge estado={p.estado} />
                <span className="text-[10px] font-bold text-gray-400 font-mono">#{p.casoId?.substring(0, 8)}</span>
              </div>
              
              <h4 className="text-lg font-bold text-prados-dark mb-2 group-hover:text-prados-teal transition-colors">
                {p.tipo}
              </h4>
              <p className="text-sm text-prados-gray line-clamp-2 mb-6 font-medium leading-relaxed">
                {p.descripcion}
              </p>

              <div className="pt-4 border-t border-gray-50 flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <div className="w-7 h-7 bg-gray-100 rounded-full flex items-center justify-center text-xs font-bold text-prados-gray">
                    {p.emailRemitente?.charAt(0).toUpperCase()}
                  </div>
                  <div className="text-[10px]">
                    <div className="font-bold text-prados-dark truncate max-w-[100px]">{p.emailRemitente}</div>
                    <div className="text-gray-400">{new Date(p.fechaCreacion).toLocaleDateString()}</div>
                  </div>
                </div>
                <button className="p-2 text-prados-teal hover:bg-teal-50 rounded-lg transition-all group-hover:translate-x-1">
                  <ArrowRight size={18} />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Detail Modal */}
      {seleccionado && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center p-4">
          <div className="absolute inset-0 bg-prados-dark/60 backdrop-blur-md" onClick={() => setSeleccionado(null)}></div>
          <div className="relative bg-white rounded-[2rem] shadow-2xl w-full max-w-2xl overflow-hidden animate-in zoom-in-95 duration-300">
            {/* Modal Header */}
            <div className="bg-prados-emerald p-8 text-white">
              <div className="flex justify-between items-start mb-6">
                <StatusBadge estado={seleccionado.estado} />
                <button onClick={() => setSeleccionado(null)} className="p-2 hover:bg-white/10 rounded-full transition-colors">
                  <Eye className="rotate-180" size={20} />
                </button>
              </div>
              <h3 className="text-3xl font-bold font-elegant leading-tight mb-2">
                Solicitud de {seleccionado.tipo}
              </h3>
              <p className="text-emerald-100/80 text-sm font-medium">Caso ID: {seleccionado.casoId}</p>
            </div>

            {/* Modal Content */}
            <div className="p-8">
              <div className="grid grid-cols-2 gap-8 mb-8">
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Remitente</label>
                  <p className="text-prados-dark font-bold flex items-center gap-2">
                    <Users size={16} className="text-prados-teal" />
                    {seleccionado.emailRemitente}
                  </p>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Fecha Registro</label>
                  <p className="text-prados-dark font-bold flex items-center gap-2">
                    <Clock size={16} className="text-prados-teal" />
                    {new Date(seleccionado.fechaCreacion).toLocaleString()}
                  </p>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Prioridad</label>
                  <p className={`font-bold flex items-center gap-2 ${
                    seleccionado.prioridad === 'ALTA' ? 'text-red-600' : 'text-amber-600'
                  }`}>
                    <AlertCircle size={16} />
                    Nivel {seleccionado.prioridad}
                  </p>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Categoría</label>
                  <p className="text-prados-dark font-bold flex items-center gap-2">
                    <FileText size={16} className="text-prados-teal" />
                    {seleccionado.categoria}
                  </p>
                </div>
              </div>

              <div className="mb-10 p-6 bg-gray-50 rounded-2xl border border-gray-100">
                <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest block mb-3">Descripción Completa</label>
                <p className="text-prados-dark font-medium leading-relaxed italic">
                  "{seleccionado.descripcion}"
                </p>
              </div>

              <div className="flex flex-col md:flex-row items-center justify-between gap-4 pt-6 border-t border-gray-100">
                <div className="w-full md:w-auto">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest block mb-2">Cambiar Estado</label>
                  <div className="flex gap-2">
                    {['PENDIENTE', 'EN_PROCESO', 'RESUELTA', 'CERRADA'].map(e => (
                      <button
                        key={e}
                        onClick={() => actualizarEstado(seleccionado.casoId, e)}
                        className={`px-3 py-1.5 rounded-lg text-[10px] font-bold transition-all border ${
                          seleccionado.estado === e 
                            ? 'bg-prados-teal text-white border-prados-teal shadow-md' 
                            : 'bg-white text-prados-gray border-gray-200 hover:border-prados-teal/50'
                        }`}
                      >
                        {e.replace('_', ' ')}
                      </button>
                    ))}
                  </div>
                </div>
                <button 
                  className="w-full md:w-auto bg-prados-dark text-white px-8 py-3 rounded-2xl font-bold hover:bg-gray-800 transition-all active:scale-95 shadow-xl shadow-gray-900/10"
                  onClick={() => setSeleccionado(null)}
                >
                  Finalizar Revisión
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
