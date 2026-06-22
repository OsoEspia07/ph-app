import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Plus, Edit2, Trash2, Home, Filter, RefreshCw } from 'lucide-react';
import {
  getApartamentos,
  createApartamento,
  updateApartamento,
  deleteApartamento,
} from '../services/api';

export default function Apartamentos() {
  const [apartamentos, setApartamentos] = useState([]);
  const [filtroBloque, setFiltroBloque] = useState('');
  const [filtroEstado, setFiltroEstado] = useState('');
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [cargando, setCargando] = useState(true);

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const cargar = async () => {
    try {
      setCargando(true);
      const data = await getApartamentos();
      setApartamentos(data || []);
    } catch (error) {
      console.error('Error cargando apartamentos:', error);
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => {
    setEditando(null);
    reset({ propietario: '', coeficiente: '', cuota2025: '', coeficienteApto: '', depositoNum: '', depositoPct: '', ocupado: false });
    setModalAbierto(true);
  };

  const abrirEditar = (apt) => {
    setEditando(apt);
    reset({ ...apt });
    setModalAbierto(true);
  };

  const cerrar = () => { setModalAbierto(false); setEditando(null); };

  const onSubmit = async (data) => {
    const payload = { 
      ...data, 
      coeficiente: parseFloat(data.coeficiente), 
      cuota2025: parseFloat(data.cuota2025 || 0), 
      coeficienteApto: parseFloat(data.coeficienteApto || 0), 
      depositoNum: parseInt(data.depositoNum || 0), 
      depositoPct: parseFloat(data.depositoPct || 0), 
      ocupado: data.confirmadoOcupado === 'true' || data.confirmadoOcupado === true 
    };
    if (editando) {
      await updateApartamento(editando.aptoId, payload);
    } else {
      await createApartamento(payload);
    }
    cerrar();
    cargar();
  };

  const eliminar = async (id) => {
    if (!window.confirm('¿Eliminar este apartamento?')) return;
    await deleteApartamento(id);
    cargar();
  };

  const bloques = [...new Set(apartamentos.map(a => a.propietario))].sort();

  const filtrados = apartamentos.filter(a => {
    const bloqueOk = !filtroBloque || a.propietario === filtroBloque;
    const estadoOk =
      !filtroEstado ||
      (filtroEstado === 'ocupado' && a.ocupado) ||
      (filtroEstado === 'disponible' && !a.ocupado);
    return bloqueOk && estadoOk;
  });

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-prados-dark font-elegant">Apartamentos</h2>
          <p className="text-sm text-prados-gray">Gestión de unidades y coeficientes</p>
        </div>
        <button className="btn-prados-primary group shadow-lg shadow-emerald-900/10" onClick={abrirCrear}>
          <Plus size={18} className="group-hover:rotate-90 transition-transform" />
          Nuevo apartamento
        </button>
      </div>

      <div className="flex flex-wrap gap-3">
        <div className="relative">
          <Filter className="absolute left-3 top-1/2 -translate-y-1/2 text-prados-gray" size={14} />
          <select 
            className="pl-9 pr-4 py-2 bg-white border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-prados-teal/20 transition-all appearance-none"
            value={filtroBloque} 
            onChange={e => setFiltroBloque(e.target.value)}
          >
            <option value="">Todos los propietarios</option>
            {bloques.map(b => <option key={b} value={b}>{b}</option>)}
          </select>
        </div>
        <div className="relative">
          <Home className="absolute left-3 top-1/2 -translate-y-1/2 text-prados-gray" size={14} />
          <select 
            className="pl-9 pr-4 py-2 bg-white border border-gray-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-prados-teal/20 transition-all appearance-none"
            value={filtroEstado} 
            onChange={e => setFiltroEstado(e.target.value)}
          >
            <option value="">Todos los estados</option>
            <option value="ocupado">Ocupados</option>
            <option value="disponible">Disponibles</option>
          </select>
        </div>
        <button 
          onClick={cargar} 
          className="p-2 text-prados-gray hover:bg-gray-100 rounded-xl transition-colors"
          title="Refrescar datos"
        >
          <RefreshCw size={18} className={cargando ? 'animate-spin' : ''} />
        </button>
      </div>

      <div className="card-prados overflow-hidden px-0 py-0 border-gray-200/60">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-gray-50/50 border-b border-gray-100">
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">ID</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Propietario</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Coeficiente</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Cuota 2025</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Estado</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {filtrados.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-6 py-12 text-center text-prados-gray italic">
                    {cargando ? 'Cargando datos...' : 'No se encontraron apartamentos'}
                  </td>
                </tr>
              ) : (
                filtrados.map(apt => (
                  <tr key={apt.aptoId} className="hover:bg-gray-50/50 transition-colors group">
                    <td className="px-6 py-4 font-semibold text-prados-dark">{apt.aptoId}</td>
                    <td className="px-6 py-4 text-prados-gray font-medium">{apt.propietario}</td>
                    <td className="px-6 py-4 font-mono text-xs">{apt.coeficiente}</td>
                    <td className="px-6 py-4 font-medium text-emerald-700">${apt.cuota2025?.toLocaleString()}</td>
                    <td className="px-6 py-4">
                      <span className={`px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                        apt.ocupado ? 'bg-gray-100 text-gray-600' : 'bg-teal-50 text-teal-700'
                      }`}>
                        {apt.ocupado ? 'Ocupado' : 'Disponible'}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button 
                          className="p-2 text-prados-teal hover:bg-teal-50 rounded-lg transition-colors"
                          onClick={() => abrirEditar(apt)}
                        >
                          <Edit2 size={16} />
                        </button>
                        <button 
                          className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors"
                          onClick={() => eliminar(apt.aptoId)}
                        >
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
        <div className="fixed inset-0 z-[60] flex items-center justify-center p-4">
          <div className="absolute inset-0 bg-prados-dark/40 backdrop-blur-sm" onClick={cerrar}></div>
          <div className="relative bg-white rounded-3xl shadow-2xl w-full max-w-lg p-8 animate-in zoom-in-95 duration-200">
            <h3 className="text-xl font-bold font-elegant text-prados-dark mb-6">
              {editando ? 'Editar apartamento' : 'Nuevo apartamento'}
            </h3>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Propietario</label>
                  <input 
                    className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none transition-all"
                    {...register('propietario', { required: 'Campo obligatorio' })} 
                  />
                  {errors.propietario && <span className="text-[10px] text-red-500">{errors.propietario.message}</span>}
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Coeficiente</label>
                  <input 
                    type="number" step="0.0001" 
                    className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none transition-all"
                    {...register('coeficiente', { required: 'Campo obligatorio' })} 
                  />
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Cuota 2025</label>
                  <input 
                    type="number" step="0.01" 
                    className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none transition-all"
                    {...register('cuota2025')} 
                  />
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Estado</label>
                  <select 
                    className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none transition-all appearance-none bg-white"
                    {...register('confirmadoOcupado')}
                  >
                    <option value={false}>Disponible</option>
                    <option value={true}>Ocupado</option>
                  </select>
                </div>
              </div>

              <div className="flex justify-end gap-3 mt-8">
                <button type="button" className="px-6 py-2 text-sm font-bold text-prados-gray hover:bg-gray-100 rounded-xl transition-all" onClick={cerrar}>
                  Cancelar
                </button>
                <button type="submit" className="btn-prados-primary shadow-lg shadow-emerald-900/10">
                  {editando ? 'Actualizar Cambios' : 'Registrar Apartamento'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
