import { useState, useEffect } from "react";
import { Link, useParams, useNavigate } from "react-router-dom";
import Box from "@mui/material/Box";
import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import FormControl from "@mui/material/FormControl";
import SaveIcon from "@mui/icons-material/Save";
import Autocomplete from "@mui/material/Autocomplete";
import CircularProgress from "@mui/material/CircularProgress";
import loanService from "../services/loan.service";
import clientService from "../services/client.service";
import toolService from "../services/tool.service";
import unitService from "../services/unit.service";

export const AddEditLoan = () => {
    const [initialDate, setInitialDate] = useState("");
    const [agreedDate, setAgreedDate] = useState("");
    const [selectedClient, setSelectedClient] = useState(null);
    const [selectedTool, setSelectedTool] = useState(null);
    const [unitId, setUnitId] = useState(null);
    const [clients, setClients] = useState([]);
    const [tools, setTools] = useState([]);
    const [loadingClients, setLoadingClients] = useState(false);
    const [loadingTools, setLoadingTools] = useState(false);
    const [loadingUnit, setLoadingUnit] = useState(false);
    const [saving, setSaving] = useState(false);
    const { id } = useParams();
    const navigate = useNavigate();
    const isEditMode = !!id;

    // Cargar clientes y herramientas al inicio
    useEffect(() => {
        setLoadingClients(true);
        clientService.getAll()
            .then((response) => {
                setClients(response.data);
            })
            .catch((error) => {
                console.log("Error al cargar clientes", error);
            })
            .finally(() => setLoadingClients(false));

        setLoadingTools(true);
        toolService.getAll()
            .then((response) => {
                setTools(response.data);
            })
            .catch((error) => {
                console.log("Error al cargar herramientas", error);
            })
            .finally(() => setLoadingTools(false));
    }, []);

    // Establecer fechas por defecto solo al montar (si no es edición)
    useEffect(() => {
        if (!isEditMode) {
            const today = new Date().toISOString().split('T')[0];
            setInitialDate(today);
            const nextWeek = new Date();
            nextWeek.setDate(nextWeek.getDate() + 7);
            setAgreedDate(nextWeek.toISOString().split('T')[0]);
        }
    }, [isEditMode]); // Solo depende de isEditMode, se ejecuta una vez al montar si no es edición

    // Si es edición, cargar datos del préstamo cuando estén disponibles clientes y herramientas
    useEffect(() => {
        if (isEditMode && clients.length > 0 && tools.length > 0) {
            loanService
                .get(id)
                .then((response) => {
                    const loan = response.data;
                    setInitialDate(loan.initialDate);
                    setAgreedDate(loan.agreedDate);
                    const client = clients.find(c => c.id === loan.clientId);
                    const tool = tools.find(t => t.id === loan.toolId);
                    setSelectedClient(client || null);
                    setSelectedTool(tool || null);
                    setUnitId(loan.unitId);
                })
                .catch((error) => {
                console.log("No se pudo crear el préstamo", error);
                if (error.response) {
                    console.log("Respuesta del servidor:", error.response.data);
                    console.log("Código de estado:", error.response.status);
                    
                    let mensajeError;
                    if (typeof error.response.data === 'string') {
                        mensajeError = error.response.data;  // Texto plano
                    } else if (error.response.data && error.response.data.message) {
                        mensajeError = error.response.data.message;  // Objeto con campo 'message'
                    } else {
                        mensajeError = JSON.stringify(error.response.data);  // Otro objeto
                    }
                    alert("Error: " + mensajeError);
                } else if (error.request) {
                    alert("No se pudo conectar con el servidor");
                } else {
                    alert("Error: " + error.message);
                }
            })
.finally(() => setSaving(false));
        }
    }, [isEditMode, id, clients, tools]);

    // Cuando se selecciona una herramienta (en creación), buscar la primera unidad disponible
    useEffect(() => {
        if (selectedTool && !isEditMode) {
            setLoadingUnit(true);
            unitService.getFirstAvailableUnitByToolId(selectedTool.id)
                .then((response) => {
                    if (response.data) {
                        setUnitId(response.data.id);
                        console.log("Unidad asignada:", response.data.id);
                    } else {
                        setUnitId(null);
                        alert("No hay unidades disponibles para esta herramienta");
                    }
                })
                .catch((error) => {
                    console.log("Error al obtener unidad disponible", error);
                    setUnitId(null);
                    alert("Error al verificar disponibilidad de unidades");
                })
                .finally(() => setLoadingUnit(false));
        }
    }, [selectedTool, isEditMode]);

    const saveLoan = (e) => {
        e.preventDefault();
        if (saving) return; // Evita clics múltiples
        setSaving(true);

        if (!initialDate || !agreedDate || !selectedClient || !selectedTool || !unitId) {
            alert("Por favor complete todos los campos y asegúrese de que haya una unidad disponible");
            return;
        }

        if (new Date(agreedDate) < new Date(initialDate)) {
            alert("La fecha de devolución no puede ser anterior a la fecha de entrega");
            return;
        }

        const loan = {
            initialDate,
            agreedDate,
            toolId: selectedTool.id,
            unitId: unitId,
            clientId: selectedClient.id
        };

        if (isEditMode) {
            alert("Los préstamos no se pueden modificar. Si necesita cambios, registre una devolución y un nuevo préstamo.");
        } else {
            loanService
                .create(loan)
                .then((response) => {
                    console.log("Préstamo creado exitosamente", response.data);
                    alert("Préstamo registrado exitosamente");
                    navigate("/loan/list");
                })
                .catch((error) => {
                    console.log("No se pudo crear el préstamo", error);
                    if (error.response) {
                        // El servidor respondió con un código de error
                        console.log("Respuesta del servidor:", error.response.data);
                        console.log("Código de estado:", error.response.status);
                        console.log("Headers:", error.response.headers);
                        alert("Error: " + error.response.data);
                    } else if (error.request) {
                        // La petición fue hecha pero no se recibió respuesta
                        console.log("No se recibió respuesta del servidor:", error.request);
                        alert("No se pudo conectar con el servidor");
                    } else {
                        // Error al configurar la petición
                        alert("Error: " + error.message);
                    }
                })
                .finally(() => setSaving(false));
        }

        console.log("Valores del formulario:", {
            initialDate,
            agreedDate,
            selectedClient,
            selectedTool,
            unitId
        });

        console.log("Préstamo a enviar (JSON):", JSON.stringify(loan, null, 2));
    };

    return (
        <Box
            display="flex"
            flexDirection="column"
            alignItems="center"
            justifyContent="center"
            sx={{ p: 3 }}
        >
            <h3>{isEditMode ? "Detalles del Préstamo" : "Registrar Nuevo Préstamo"}</h3>
            {isEditMode && (
                <p style={{ color: 'orange' }}>Los préstamos no se pueden modificar. Esta vista es solo informativa.</p>
            )}
            <hr />
            <Box component="form" sx={{ width: '100%', maxWidth: 500 }}>
                {/* Autocomplete para Cliente */}
                <FormControl fullWidth sx={{ mb: 2 }}>
                    <Autocomplete
                        options={clients}
                        loading={loadingClients}
                        value={selectedClient}
                        onChange={(event, newValue) => setSelectedClient(newValue)}
                        getOptionLabel={(option) => `${option.name} (${option.rut})`}
                        disabled={isEditMode}
                        renderInput={(params) => (
                            <TextField
                                {...params}
                                label="Cliente"
                                required
                                placeholder="Seleccione un cliente"
                                InputProps={{
                                    ...params.InputProps,
                                    endAdornment: (
                                        <>
                                            {loadingClients ? <CircularProgress color="inherit" size={20} /> : null}
                                            {params.InputProps.endAdornment}
                                        </>
                                    ),
                                }}
                            />
                        )}
                    />
                </FormControl>

                {/* Autocomplete para Herramienta */}
                <FormControl fullWidth sx={{ mb: 2 }}>
                    <Autocomplete
                        options={tools}
                        loading={loadingTools}
                        value={selectedTool}
                        onChange={(event, newValue) => setSelectedTool(newValue)}
                        getOptionLabel={(option) => `${option.name} (Stock: ${option.stock})`}
                        disabled={isEditMode}
                        renderInput={(params) => (
                            <TextField
                                {...params}
                                label="Herramienta"
                                required
                                placeholder="Seleccione una herramienta"
                                InputProps={{
                                    ...params.InputProps,
                                    endAdornment: (
                                        <>
                                            {loadingTools ? <CircularProgress color="inherit" size={20} /> : null}
                                            {params.InputProps.endAdornment}
                                        </>
                                    ),
                                }}
                            />
                        )}
                    />
                </FormControl>

                {/* Campo de unidad (solo lectura) */}
                <FormControl fullWidth sx={{ mb: 2 }}>
                    <TextField
                        label="Unidad Asignada"
                        value={unitId ? `Unidad #${unitId}` : (loadingUnit ? "Buscando unidad..." : "No disponible")}
                        variant="outlined"
                        InputProps={{ readOnly: true }}
                        helperText={unitId ? "Unidad asignada automáticamente" : "Seleccione una herramienta con unidades disponibles"}
                    />
                </FormControl>

                <FormControl fullWidth sx={{ mb: 2 }}>
                    <TextField
                        label="Fecha de Entrega"
                        type="date"
                        value={initialDate}
                        onChange={(e) => setInitialDate(e.target.value)}
                        required
                        InputLabelProps={{ shrink: true }}
                        disabled={isEditMode}
                        helperText="Fecha en que se entrega la herramienta"
                    />
                </FormControl>

                <FormControl fullWidth sx={{ mb: 3 }}>
                    <TextField
                        label="Fecha Acordada de Devolución"
                        type="date"
                        value={agreedDate}
                        onChange={(e) => setAgreedDate(e.target.value)}
                        required
                        InputLabelProps={{ shrink: true }}
                        disabled={isEditMode}
                        helperText="Fecha pactada para la devolución"
                    />
                </FormControl>

                {!isEditMode && (
                    <FormControl>
                        <Button
                            variant="contained"
                            color="primary"
                            onClick={saveLoan}
                            startIcon={<SaveIcon />}
                            disabled={!selectedClient || !selectedTool || !unitId || loadingUnit}
                        >
                            Guardar
                        </Button>
                    </FormControl>
                )}
            </Box>
            <hr style={{ width: '100%', margin: '20px 0' }} />
            <Link to="/loan/list" style={{ textDecoration: 'none' }}>
                <Button variant="outlined" color="primary">
                    Volver a la Lista
                </Button>
            </Link>
        </Box>
    );
};