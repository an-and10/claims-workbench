import { Link, Route, Routes } from 'react-router';
import { CaseloadPage } from './caseload/CaseloadPage.jsx';
import { ClaimPage } from './claim/ClaimPage.jsx';

export function App() {
  return (
    <>
      <header className="app-header">Claims Workbench</header>
      <main>
        <Routes>
          <Route path="/" element={<CaseloadPage />} />
          <Route path="/claims/:id" element={<ClaimPage />} />
          <Route path="*" element={<PageNotFound />} />
        </Routes>
      </main>
    </>
  );
}

function PageNotFound() {
  return (
    <p>
      This page does not exist. <Link to="/">Go to your caseload</Link>
    </p>
  );
}
