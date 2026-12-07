import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import BeneficiariesPage from './pages/BeneficiariesPage'
import TransfersPage from './pages/TransfersPage'
import AssistantPage from './pages/AssistantPage'

export default function App() {
  return (
    <div className="page">
      <header className="site-header">
        <div className="container">
          <div className="brand">
            <span className="brand-title">Banque en ligne</span>
            <span className="brand-subtitle">Gestion des bénéficiaires et des virements</span>
          </div>
          <nav>
            <NavLink to="/beneficiaires">Bénéficiaires</NavLink>
            <NavLink to="/virements">Virements</NavLink>
            <NavLink to="/assistant">Assistant</NavLink>
          </nav>
        </div>
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<Navigate to="/beneficiaires" replace />} />
          <Route path="/beneficiaires" element={<BeneficiariesPage />} />
          <Route path="/virements" element={<TransfersPage />} />
          <Route path="/assistant" element={<AssistantPage />} />
        </Routes>
      </main>
      <footer className="site-footer">
        <div className="container">ENSET Mohammedia · Systèmes distribués · 2026</div>
      </footer>
    </div>
  )
}
