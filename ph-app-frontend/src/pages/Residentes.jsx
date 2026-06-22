import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { 
  User, 
  Mail, 
  Phone, 
  Home, 
  Shield, 
  Plus, 
  Edit2, 
  Trash2, 
  RefreshCw, 
  Search,
  CheckCircle2,
  XCircle,
  MoreVertical
} from 'lucide-react';
import {
  getResidentes,
  createResidente,
  updateResidente,
  deleteResidente,
  getApartamentos
} from '../services/api';

const ROLES = ['PROPIETARIO', 'INQUILINO', 'ADMINISTRADOR'];

const RoleBadge = ({ rol }) => {
  const configs = {
    PROPIETARIO: 'bg-emerald-50 text-emerald-700 border-emerald-100',
    INQUILINO: 'bg-blue-50 text-blue-700 border-blue-100',
    ADMINISTRADOR: 'bg-purple-50 text-purple-700 border-purple-100',
  };
  return (
    <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border uppercase tracking-wider ${configs[rol] || 'bg-gray-50 text-gray-600 border-gray-100'}`}>
      {rol}
    </span>
  );
};

export default function Residentes() {
  const [residentes, setResidentes] = useState([]);
  const [apartamentos, setApartamentos] = useState([]);
  const [filtroActivo, setFiltroActivo] = useState('');
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [refrescando, setRefrescando] = useState(false);
  const [guardando, setGuardando] = useState(false);

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const cargar = async () => {
    try {
      setCargando(true);
      const [dataResidentes, dataApartamentos] = await Promise.all([
        getResidentes(),
        getApartamentos(),
      ]);
      setResidentes(dataResidentes || []);
      setApartamentos(dataApartamentos || []);
    } catch (error) {
      console.error('Error cargando residentes:', error);
      setResidentes([]);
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

  const abrirCrear = () => {
    setEditando(null);
    reset({ nombre: '', email: '', telefono: '', rol: 'PROPIETARIO', activo: true });
    setModalAbierto(true);
  };

  const abrirEditar = (res) => {
    setEditando(res);
    reset({ ...res, activo: res.activo, apartamento: res.apartamento?.id });
    setModalAbierto(true);
  };

  const cerrar = () => { setModalAbierto(false); setEditando(null); };

  const onSubmit = async (data) => {
    try {
      setGuardando(true);
      const payload = {
        ...data,
        activo: String(data.activo) === 'true',
        apartamento: { id: parseInt(data.apartamento) },
      };
      if (editando) {
        await updateResidente(editando.id, payload);
      } else {
        await createResidente(payload);
      }
      cerrar();
      await cargar();
    } catch (error) {
      console.error('Error guardando residente:', error);
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async (id) => {
    if (!window.confirm('¿Eliminar este residente?')) return;
    try {
      await deleteResidente(id);
      await cargar();
    } catch (error) {
      console.error('Error eliminando residente:', error);
    }
  };

  const filtrados = residentes.filter(r => {
    if (!filtroActivo) return true;
    return filtroActivo === 'activo' ? r.activo : !r.activo;
  });

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-prados-dark font-elegant tracking-tight">Directorio de Residentes</h2>
          <p className="text-sm text-prados-gray">Gestión de propietarios e inquilinos</p>
        </div>
        <div className="flex gap-3">
          <button
            className="p-2.5 text-prados-gray bg-white border border-gray-200 rounded-xl hover:bg-gray-50 transition-all shadow-sm"
            onClick={refrescar}
            disabled={refrescando}
          >
            <RefreshCw size={18} className={refrescando ? 'animate-spin' : ''} />
          </button>
          <button className="btn-prados-primary shadow-lg shadow-emerald-900/10" onClick={abrirCrear}>
            <Plus size={18} />
            Vincular Residente
          </button>
        </div>
      </div>

      <div className="flex items-center gap-4">
        <div className="relative flex-1 max-w-xs">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={16} />
          <select 
            value={filtroActivo} 
            onChange={e => setFiltroActivo(e.target.value)}
            className="w-full pl-10 pr-4 py-2.5 bg-white border border-gray-200 rounded-xl text-xs font-bold focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none cursor-pointer"
          >
            <option value="">Estado: Todos</option>
            <option value="activo">Residentes Activos</option>
            <option value="inactivo">Historial / Inactivos</option>
          </select>
        </div>
      </div>

      <div className="card-prados overflow-hidden px-0 py-0 border-gray-200/60 shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-gray-50/50 border-b border-gray-100">
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-center">IA</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Información Personal</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Ubicación</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Rol & Estatus</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50 bg-white">
              {cargando ? (
                <tr><td colSpan={5} className="px-6 py-20 text-center text-prados-gray animate-pulse font-medium">Buscando en registros...</td></tr>
              ) : filtrados.length === 0 ? (
                <tr><td colSpan={5} className="px-6 py-20 text-center text-prados-gray italic">No hay residentes registrados</td></tr>
              ) : (
                filtrados.map(res => (
                  <tr key={res.id} className="hover:bg-gray-50/50 transition-colors group">
                    <td className="px-6 py-4">
                      <div className="flex justify-center">
                        <div className="w-10 h-10 rounded-full bg-prados-emerald/10 border border-prados-emerald/20 flex items-center justify-center text-prados-emerald font-bold">
                          {res.nombre?.charAt(0).toUpperCase()}
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-col">
                        <span className="text-sm font-bold text-prados-dark leading-tight">{res.nombre}</span>
                        <span className="text-[10px] text-prados-gray flex items-center gap-1 mt-0.5">
                          <Mail size={10} /> {res.email}
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2 text-xs font-semibold text-prados-dark">
                        <Home size={14} className="text-prados-teal" />
                        {res.apartamento ? `Bloque ${res.apartamento.bloque} — ${res.apartamento.numero}` : 'Sin asignación'}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-col gap-1.5">
                        <RoleBadge rol={res.rol} />
                        <span className={`inline-flex items-center gap-1 text-[9px] font-bold uppercase tracking-tighter ${res.activo ? 'text-emerald-600' : 'text-gray-400'}`}>
                          {res.activo ? <CheckCircle2 size={10} /> : <XCircle size={10} />}
                          {res.activo ? 'Cuenta Activa' : 'Desactivado'}
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button className="p-2 text-prados-teal hover:bg-teal-50 rounded-lg transition-colors" onClick={() => abrirEditar(res)}>
                          <Edit2 size={16} />
                        </button>
                        <button className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors" onClick={() => eliminar(res.id)}>
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {modalAbierto && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center p-4">
          <div className="absolute inset-0 bg-prados-dark/60 backdrop-blur-md" onClick={cerrar}></div>
          <div className="relative bg-white rounded-[2.5rem] shadow-2xl w-full max-w-2xl overflow-hidden animate-in zoom-in-95 duration-300">
            <div className="bg-prados-dark p-8 text-white relative h-32 flex items-center">
              <h3 className="text-3xl font-bold font-elegant">{editando ? 'Editar Perfil' : 'Nuevo Residente'}</h3>
              <div className="absolute -bottom-10 right-10 w-20 h-20 rounded-3xl bg-prados-teal shadow-xl flex items-center justify-center text-white rotate-12 group hover:rotate-0 transition-transform">
                <User size={32} />
              </div>
            </div>

            <form onSubmit={handleSubmit(onSubmit)} className="p-8 pt-12">
              <div className="grid grid-cols-2 gap-6">
                <div className="space-y-1 col-span-2 md:col-span-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Nombre Completo</label>
                  <input className="w-full px-5 py-3 bg-gray-50 border border-gray-100 rounded-2xl text-sm font-medium focus:ring-4 focus:ring-prados-teal/5 focus:border-prados-teal outline-none transition-all" {...register('nombre', { required: 'Campo obligatorio' })} />
                  {errors.nombre && <span className="text-[10px] text-red-500 font-bold">{errors.nombre.message}</span>}
                </div>
                <div className="space-y-1 col-span-2 md:col-span-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Correo Electrónico</label>
                  <input type="email" className="w-full px-5 py-3 bg-gray-50 border border-gray-100 rounded-2xl text-sm font-medium focus:ring-4 focus:ring-prados-teal/5 focus:border-prados-teal outline-none transition-all" {...register('email', { required: 'Campo obligatorio' })} />
                  {errors.email && <span className="text-[10px] text-red-500 font-bold">{errors.email.message}</span>}
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Número Telefónico</label>
                  <input className="w-full px-5 py-3 bg-gray-50 border border-gray-100 rounded-2xl text-sm font-medium focus:ring-4 focus:ring-prados-teal/5 focus:border-prados-teal outline-none transition-all" {...register('telefono', { required: 'Campo obligatorio' })} />
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Apartamento Asignado</label>
                  <select className="w-full px-5 py-3 bg-gray-50 border border-gray-100 rounded-2xl text-sm font-medium focus:ring-4 focus:ring-prados-teal/5 focus:border-prados-teal outline-none transition-all appearance-none" {...register('apartamento', { required: 'Campo obligatorio' })}>
                    <option value="">Seleccionar unidad...</option>
                    {apartamentos.map(a => (
                      <option key={a.id} value={a.id}>
                        B-{a.bloque} — APT {a.numero}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Rol de Usuario</label>
                  <div className="flex gap-2">
                    {ROLES.map(r => (
                      <label key={r} className="flex-1">
                        <input type="radio" value={r} className="peer hidden" {...register('rol')} />
                        <div className="px-1 py-3 text-[10px] font-bold text-center border border-gray-100 rounded-xl cursor-pointer peer-checked:bg-prados-teal peer-checked:text-white peer-checked:border-prados-teal transition-all">
                          {r.substring(0, 4)}
                        </div>
                      </label>
                    ))}
                  </div>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Estado de Cuenta</label>
                  <select className="w-full px-5 py-3 bg-gray-50 border border-gray-100 rounded-2xl text-sm font-medium focus:ring-4 focus:ring-prados-teal/5 focus:border-prados-teal outline-none transition-all appearance-none" {...register('activo')}>
                    <option value={true}>Activo</option>
                    <option value={false}>Inactivo</option>
                  </select>
                </div>
              </div>

              <div className="flex justify-end gap-3 mt-10">
                <button type="button" className="px-8 py-3 text-sm font-bold text-gray-400 hover:text-prados-dark transition-colors" onClick={cerrar}>Descartar</button>
                <button type="submit" disabled={guardando} className="bg-prados-emerald text-white px-10 py-3 rounded-2xl font-bold hover:bg-emerald-600 transition-all shadow-xl shadow-emerald-900/20 active:scale-95 disabled:opacity-50">
                  {guardando ? 'Sincronizando...' : 'Guardar Cambios'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
