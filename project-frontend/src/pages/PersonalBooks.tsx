import React, { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import UserProfile from "../components/PersonalBooks/UserProfile";
import BooksList from "../components/PersonalBooks/BooksList";
import PersonalBooksDashboard from "../components/PersonalBooks/PersonalBooksDashboard";
import { useUserContext } from "../context/UserContext";

interface PersonalBooksProps {
  defaultIdentifier?: string; // usuário logado
}

const PersonalBooks: React.FC<PersonalBooksProps> = ({ defaultIdentifier }) => {
  const { identifier: urlIdentifier } = useParams<{ identifier?: string }>();
  const navigate = useNavigate();
  const { user } = useUserContext(); // ✅ pega o usuário logado


  // Identificador inicial: URL > props > ""
  const initialIdentifier = urlIdentifier || defaultIdentifier || "";

  const [searchInput, setSearchInput] = useState<string>(initialIdentifier);
  const [profileIdentifier, setProfileIdentifier] = useState<string | null>(null);
  const [booksIdentifier, setBooksIdentifier] = useState<string | null>(null);
  const [dashboardIdentifier, setDashboardIdentifier] = useState<string | null>(null);

  // Atualiza searchInput se o usuário logado mudar (apenas quando não houver parâmetro na URL)
  useEffect(() => {
    if (!urlIdentifier && defaultIdentifier) {
      setSearchInput(defaultIdentifier);
    }
  }, [defaultIdentifier, urlIdentifier]);

  const handleSearch = () => {
    const trimmed = searchInput.trim();
    if (!trimmed) return;

    let urlNeedsUpdate = false;

    const updateIdentifier = (
      detailId: string,
      setIdentifier: React.Dispatch<React.SetStateAction<string | null>>
    ) => {
      const detail = document.getElementById(detailId) as HTMLDetailsElement;
      if (detail?.open) {
        setIdentifier(trimmed); // always set trimmed, even if same as before
        urlNeedsUpdate = true;
      }
    };

    updateIdentifier("profileDetails", setProfileIdentifier);
    updateIdentifier("booksDetails", setBooksIdentifier); // will trigger BooksList fetch
    updateIdentifier("dashboardDetails", setDashboardIdentifier);

    // Update URL only if at least one section is updated
    if (urlNeedsUpdate) {
      navigate(`/personal-books/${encodeURIComponent(trimmed)}`, { replace: true });
    }
  };




  const handleReset = () => {
    if (!user) return; // garante que temos o usuário logado

    // Atualiza o input para o email do usuário logado
    setSearchInput(user.email);

    // Limpa os identificadores das seções
    setProfileIdentifier(null);
    setBooksIdentifier(null);
    setDashboardIdentifier(null);

    // Fecha os detalhes
    const profileDetail = document.getElementById("profileDetails") as HTMLDetailsElement;
    const booksDetail = document.getElementById("booksDetails") as HTMLDetailsElement;
    const dashboardDetail = document.getElementById("dashboardDetails") as HTMLDetailsElement;

    if (profileDetail) profileDetail.open = false;
    if (booksDetail) booksDetail.open = false;
    if (dashboardDetail) dashboardDetail.open = false;

    // Navega para a rota sem parâmetro
    navigate("/personal-books", { replace: true });
  };



  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") handleSearch();
  };

  const handleDetailToggle = (
    e: React.SyntheticEvent<HTMLDetailsElement>,
    setIdentifier: React.Dispatch<React.SetStateAction<string | null>>
  ) => {
    if (e.currentTarget.open) {
      const id = searchInput.trim() || urlIdentifier || defaultIdentifier;
      if (!id) {
        e.currentTarget.open = false;
        return;
      }

      // Only update if different from current value
      setIdentifier((prev) => (prev !== id ? id : prev));
    } else {
      setIdentifier(null);
    }
  };



  return (
    <div className="container">
      <div className="column" style={{ flex: 1 }}>
        <h1>Perfil, Livros e Dashboard</h1>

        <div style={{ display: "flex", gap: "0.5rem" }}>
          <input
            type="text"
            placeholder="Nickname ou email"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            onKeyPress={handleKeyPress}
            style={{ padding: "0.5rem", flex: 1 }}
          />
          <button onClick={handleSearch} disabled={!searchInput.trim()}>
            Pesquisar
          </button>
          <button onClick={handleReset}>Resetar</button>
        </div>

        <div className="spacer" />
        <div className="spacer" />

        <details id="profileDetails" onToggle={(e) => handleDetailToggle(e, setProfileIdentifier)}>
          <summary>Profile</summary>
          {profileIdentifier ? <UserProfile identifier={profileIdentifier} /> : <p>Abra esta seção para carregar o perfil</p>}
        </details>

        <div className="spacer" />
        <div className="spacer" />

        <details id="booksDetails" onToggle={(e) => handleDetailToggle(e, setBooksIdentifier)}>
          <summary>Books</summary>
          {booksIdentifier ? <BooksList identifier={booksIdentifier} /> : <p>Abra esta seção para carregar os livros</p>}
        </details>

        <div className="spacer" />
        <div className="spacer" />

        <details id="dashboardDetails" onToggle={(e) => handleDetailToggle(e, setDashboardIdentifier)}>
          <summary>Dashboard</summary>
          {dashboardIdentifier ? <PersonalBooksDashboard identifier={dashboardIdentifier} /> : <p>Abra esta seção para carregar o dashboard</p>}
        </details>
      </div>
    </div>
  );
};

export default PersonalBooks;
