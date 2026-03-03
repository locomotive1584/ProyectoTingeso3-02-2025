import './App.css'
import {BrowserRouter as Router, Route, Routes} from 'react-router-dom'
import { DefaultPage } from './components/DefaultPage'
import TopBar from './components/TopBar'
import { AddEditClient } from './components/AddEditClient'
import { ClientList } from './components/ClientList'
import { ToolList } from './components/ToolList';
import { AddEditTool } from './components/AddEditTool';
import { LoanList } from './components/LoanList';
import { AddEditLoan } from './components/AddEditLoan';
import { DevolutionList } from './components/DevolutionList';
import { AddDevolution } from './components/AddDevolution';
import { BillManagement } from './components/BillManagement';
import { KardexList } from './components/KardexList';
import { AddEditKardex } from './components/AddEditKardex';
import { MovementList } from './components/MovementList';
import { AddMovement } from './components/AddMovement';
import { ActiveLoansReport } from './components/ActiveLoansReport';
import { DelayedClientsReport } from './components/DelayedClientsReport';
import { TopToolsReport } from './components/TopToolsReport';
import { UnitList } from './components/UnitList';
import { AddEditUnit } from './components/AddEditUnit';
import { CreateMultipleUnits } from './components/CreateMultipleUnits';
import DeleteAllData from './components/DeleteAllData';
import { useKeycloak } from "@react-keycloak/web";
import { ReactKeycloakProvider } from '@react-keycloak/web';
import keycloak from './services/keycloak';

function App() {

  const { keycloak, initialized } = useKeycloak();

  if (!initialized) return <div>Cargando...</div>;

  const isLoggedIn = keycloak.authenticated;
  const roles = keycloak.tokenParsed?.realm_access?.roles || [];

  const PrivateRoute = ({ element, rolesAllowed }) => {
    if (!isLoggedIn) {
      keycloak.login();
      return null;
    }
    if (rolesAllowed && !rolesAllowed.some(r => roles.includes(r))) {
      return <h2>No tienes permiso para ver esta página</h2>;
    }
    return element;
  };

  if (!isLoggedIn) { 
    keycloak.login(); 
    return null; 
  }  


  return (
    <Router>
      <div className='container'>
        <TopBar/>
        <Routes>
          <Route 
            path="*"
            element={<PrivateRoute element={<DefaultPage/>} rolesAllowed={["USER","ADMIN"]} />}
            />

          <Route 
            path="/client/edit/:id" element={<PrivateRoute element={<AddEditClient/>} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/admin/delete-all" element={<PrivateRoute element={<DeleteAllData/>} rolesAllowed={["ADMIN"]} />}/>
          <Route path="/client/add" element={<PrivateRoute element={<AddEditClient/>} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="client/list" element={<PrivateRoute element={<ClientList/>} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/tool/list" element={<PrivateRoute element={<ToolList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/tool/add" element={<PrivateRoute element={<AddEditTool />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/tool/edit/:id" element={<PrivateRoute element={<AddEditTool />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/list" element={<PrivateRoute element={<LoanList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/add" element={<PrivateRoute element={<AddEditLoan />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/edit/:id" element={<PrivateRoute element={<AddEditLoan />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/devolution/list" element={<PrivateRoute element={<DevolutionList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/devolution/add" element={<PrivateRoute element={<AddDevolution />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/list" element={<PrivateRoute element={<LoanList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/add" element={<PrivateRoute element={<AddEditLoan />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/loan/edit/:id" element={<PrivateRoute element={<AddEditLoan />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/devolution/list" element={<PrivateRoute element={<DevolutionList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/devolution/add" element={<PrivateRoute element={<AddDevolution />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/bills/manage" element={<PrivateRoute element={<BillManagement />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/kardex/list" element={<PrivateRoute element={<KardexList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/kardex/add" element={<PrivateRoute element={<AddEditKardex />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/kardex/edit/:id" element={<PrivateRoute element={<AddEditKardex />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/movements/list" element={<PrivateRoute element={<MovementList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/movements/add" element={<PrivateRoute element={<AddMovement />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/reports/active-loans" element={<PrivateRoute element={<ActiveLoansReport />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/reports/delayed-clients" element={<PrivateRoute element={<DelayedClientsReport />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/reports/top-tools" element={<PrivateRoute element={<TopToolsReport />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/unit/list" element={<PrivateRoute element={<UnitList />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/unit/add" element={<PrivateRoute element={<AddEditUnit />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/unit/edit/:id" element={<PrivateRoute element={<AddEditUnit />} rolesAllowed={["USER","ADMIN"]} />}/>
          <Route path="/unit/create-multiple" element={<PrivateRoute element={<CreateMultipleUnits />} rolesAllowed={["USER","ADMIN"]} />}/>
        </Routes>
      </div>
    </Router>
  )
}

export default App