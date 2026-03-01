// DeleteAllData.jsx
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Paper from "@mui/material/Paper";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import AlertTitle from "@mui/material/AlertTitle";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import Grid from "@mui/material/Grid";
import CircularProgress from "@mui/material/CircularProgress";
import DeleteForeverIcon from "@mui/icons-material/DeleteForever";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";

// Importar todos los servicios
import clientService from "../services/client.service";
import toolService from "../services/tool.service";
import loanService from "../services/loan.service";
import devolutionService from "../services/devolution.service";
import unitService from "../services/unit.service";
import kardexService from "../services/kardex.service";
import movementService from "../services/movement.service";
// import billService from "../services/bill.service"; // si existe

const DeleteAllData = () => {
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const [selectedEntity, setSelectedEntity] = useState(null);
    const [dialogOpen, setDialogOpen] = useState(false);
    const [result, setResult] = useState({ success: false, message: "" });

    // Lista de entidades con su nombre, servicio y color
    const entities = [
        { name: "Clientes", service: clientService, color: "error" },
        { name: "Herramientas", service: toolService, color: "error" },
        { name: "Préstamos", service: loanService, color: "error" },
        { name: "Devoluciones", service: devolutionService, color: "error" },
        { name: "Unidades", service: unitService, color: "error" },
        { name: "Kardex", service: kardexService, color: "error" },
        { name: "Movimientos", service: movementService, color: "error" },
        // { name: "Tarifas", service: billService, color: "error" },
    ];

    const handleOpenDialog = (entity) => {
        setSelectedEntity(entity);
        setDialogOpen(true);
    };

    const handleCloseDialog = () => {
        setDialogOpen(false);
        setSelectedEntity(null);
    };

    const handleDeleteAll = async () => {
        if (!selectedEntity) return;
        
        setDialogOpen(false);
        setLoading(true);
        setResult({ success: false, message: "" });

        try {
            const response = await selectedEntity.service.deleteAll();
            setResult({
                success: true,
                message: `Todos los registros de ${selectedEntity.name} han sido eliminados correctamente.`
            });
            console.log(`Delete all ${selectedEntity.name} success:`, response.data);
        } catch (error) {
            console.error(`Error deleting all ${selectedEntity.name}:`, error);
            setResult({
                success: false,
                message: `Error al eliminar registros de ${selectedEntity.name}: ${error.response?.data?.message || error.message}`
            });
        } finally {
            setLoading(false);
        }
    };

    return (
        <Box sx={{ p: 3, maxWidth: 800, mx: 'auto' }}>
            <Button
                startIcon={<ArrowBackIcon />}
                onClick={() => navigate("/")}
                sx={{ mb: 2 }}
            >
                Volver al Inicio
            </Button>

            <Paper sx={{ p: 3, bgcolor: '#fff3e0' }}>
                <Typography variant="h4" gutterBottom color="error">
                    ⚠️ Área de Eliminación Masiva
                </Typography>
                <Typography variant="body1" paragraph>
                    Esta página permite eliminar TODOS los registros de una entidad. 
                    Esta acción es irreversible. Utilícela solo en casos necesarios 
                    (como reiniciar datos de prueba).
                </Typography>
                <Typography variant="body2" color="textSecondary">
                    Nota: Esta página no está enlazada desde el menú principal. 
                    Solo puede acceder escribiendo la URL directamente.
                </Typography>
            </Paper>

            {result.message && (
                <Alert severity={result.success ? "success" : "error"} sx={{ mt: 2 }}>
                    <AlertTitle>{result.success ? "Éxito" : "Error"}</AlertTitle>
                    {result.message}
                </Alert>
            )}

            <Box sx={{ mt: 3 }}>
                <Typography variant="h5" gutterBottom>
                    Seleccione la entidad a limpiar:
                </Typography>
                <Grid container spacing={2}>
                    {entities.map((entity) => (
                        <Grid item xs={12} sm={6} md={4} key={entity.name}>
                            <Button
                                variant="contained"
                                color={entity.color}
                                fullWidth
                                size="large"
                                startIcon={<DeleteForeverIcon />}
                                onClick={() => handleOpenDialog(entity)}
                                disabled={loading}
                                sx={{ py: 2 }}
                            >
                                {entity.name}
                            </Button>
                        </Grid>
                    ))}
                </Grid>
            </Box>

            {loading && (
                <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
                    <CircularProgress />
                </Box>
            )}

            {/* Diálogo de confirmación */}
            <Dialog open={dialogOpen} onClose={handleCloseDialog}>
                <DialogTitle>Confirmar eliminación masiva</DialogTitle>
                <DialogContent>
                    <DialogContentText>
                        ¿Está seguro de que desea eliminar TODOS los registros de {selectedEntity?.name}?
                        Esta acción no se puede deshacer.
                    </DialogContentText>
                </DialogContent>
                <DialogActions>
                    <Button onClick={handleCloseDialog} color="primary">
                        Cancelar
                    </Button>
                    <Button onClick={handleDeleteAll} color="error" variant="contained" autoFocus>
                        Eliminar todo
                    </Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
};

export default DeleteAllData;