import React, { useState, useEffect, useRef } from "react";
import personalBooksDashboardApi from "../../services/personalBooksDashboardApi";
import type { DashboardStats, DashboardFilters } from "../../services/personalBooksDashboardApi";

import {
  BOOK_CATEGORIES,
  BOOK_FORMATS,
  BOOK_LANGUAGES,
  BOOK_READING_STATUSES,
} from "../../types/PersonalBook";

interface PersonalBooksDashboardProps {
  identifier: string;
  initialFilters?: DashboardFilters;
}

interface FilterOption<T> {
  label: string;
  value: T;
}

interface FilterGroupProps<T extends string | boolean | undefined> {
  label: string;
  keyName: keyof DashboardFilters;
  options: FilterOption<T>[];
  type?: "checkbox" | "radio";
  filters: DashboardFilters;
  setFilters: React.Dispatch<React.SetStateAction<DashboardFilters>>;
  withSelectAll?: boolean;
}

function FilterGroup<T extends string | boolean | undefined>({
  label,
  keyName,
  options,
  type = "checkbox",
  filters,
  setFilters,
  withSelectAll = false,
}: FilterGroupProps<T>) {
  const current = filters[keyName];

  const handleChange = (value: T) => {
    setFilters(prev => {
      if (type === "radio") return { ...prev, [keyName]: value };

      const arr = (prev[keyName] as T[] | undefined) ?? [];
      const updated = arr.includes(value)
        ? arr.filter(v => v !== value)
        : [...arr, value];

      return { ...prev, [keyName]: updated.length ? updated : undefined };
    });
  };

  const selectAll = () =>
    setFilters(prev => ({ ...prev, [keyName]: options.map(o => o.value) as any }));

  const deselectAll = () => setFilters(prev => ({ ...prev, [keyName]: [] }));

  return (
    <fieldset style={{ marginBottom: "1rem" }}>
      <legend>{label}</legend>
      {withSelectAll && (
        <div style={{ marginBottom: "0.5rem" }}>
          <button type="button" onClick={selectAll} style={{ marginRight: "0.5rem" }}>Marcar todos</button>
          <button type="button" onClick={deselectAll}>Desmarcar todos</button>
        </div>
      )}
      {options.map(opt => (
        <label key={String(opt.value)} style={{ display: "block" }}>
          <input
            type={type}
            name={String(keyName)}
            checked={type === "radio"
              ? current === opt.value
              : (current as T[] | undefined)?.includes(opt.value) || false}
            onChange={() => handleChange(opt.value)}
          />
          {opt.label}
        </label>
      ))}
    </fieldset>
  );
}

const PersonalBooksDashboard: React.FC<PersonalBooksDashboardProps> = ({ identifier, initialFilters = {} }) => {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [filters, setFilters] = useState<DashboardFilters>(initialFilters);
  const [appliedFilters, setAppliedFilters] = useState<DashboardFilters>(initialFilters);

  const [availableAuthors, setAvailableAuthors] = useState<string[]>([]);
  const [detailsOpen, setDetailsOpen] = useState<Record<string, boolean>>({
    status: false,
    format: false,
    language: false,
    categories: false,
    authors: false,
    favorite: false,
  });

  const [statsDetailsOpen, setStatsDetailsOpen] = useState<Record<string, boolean>>({
    resumo: false,
    categoria: false,
    formato: false,
    idioma: false,
    status: false,
    autores: false,
    notas: false,
  });

  const lastFetched = useRef<{ id: string; filters: DashboardFilters } | null>(null);

  const fetchStats = () => {
    // Check if we already fetched this combination
    if (
      lastFetched.current &&
      lastFetched.current.id === identifier &&
      JSON.stringify(lastFetched.current.filters) === JSON.stringify(appliedFilters)
    ) {
      return; // same request already fetched
    }

    lastFetched.current = { id: identifier, filters: appliedFilters };

    setLoading(true);
    setError(null);
    // inside fetchStats
    personalBooksDashboardApi
      .getDashboard(identifier, appliedFilters)
      .then((data) => {
        if (!data) {
          setError("Dashboard owner not found.");
          setStats(null);
          return;
        }
        setStats(data);
        const authorsSet = new Set(
          Object.keys(data.authorCount).filter((a) => a?.trim())
        );
        setAvailableAuthors(Array.from(authorsSet).sort());
      })
      .catch((err) => {
        console.error(err);
        setError("Dashboard owner not found.");
        setStats(null);
      })
      .finally(() => setLoading(false));

    // Then, at the top of the component, replace your current loading/error checks:
    if (loading) return <p>Carregando dashboard...</p>;

  };


  const toggleStatsDetail = (key: string, open: boolean) => {
    setStatsDetailsOpen(prev => ({ ...prev, [key]: open }));
    // Only fetch stats if opening a section for the first time
    if (open && !stats) {
      fetchStats();
    }
  };

  useEffect(() => { fetchStats(); }, [identifier, appliedFilters]);

  useEffect(() => {
    if (!stats) return;
    const authorsSet = new Set(Object.keys(stats.authorCount).filter(a => a?.trim()));
    setAvailableAuthors(Array.from(authorsSet).sort());
  }, [stats]);

  const toggleDetails = (key: string, open: boolean) => {
    setDetailsOpen(prev => ({ ...prev, [key]: open }));
  };

  const resetFilters = () => setFilters({ ...initialFilters });

  if (loading) return <p>Carregando dashboard...</p>;

  return (
    <div className="container">

  {/* Stats Column */}
  <div className="column" style={{ flex: 1.25 }}>
    {loading && <p>Carregando dashboard...</p>}
    {error && <p style={{ color: "red" }}>{error}</p>}
    {!loading && !error && !stats && <p>Nenhum dado encontrado.</p>}

    {!loading && !error && stats && (
      <>
        {[
          { key: "resumo", label: "Resumo", content: () => (
            <ul>
              <li>Total de livros: {stats.totalBooks}</li>
              <li>Total de favoritos: {stats.favoriteCount}</li>
            </ul>
          )},
          { key: "categoria", label: "Por categoria", content: () => (
            <ul>{Object.entries(stats.categoryCount || {}).map(([c, n]) => <li key={c}>{c}: {n}</li>)}</ul>
          )},
          { key: "formato", label: "Por formato", content: () => (
            <ul>{Object.entries(stats.formatCount || {}).map(([f, n]) => <li key={f}>{f}: {n}</li>)}</ul>
          )},
          { key: "idioma", label: "Por idioma", content: () => (
            <ul>{Object.entries(stats.languageCount || {}).map(([l, n]) => <li key={l}>{l}: {n}</li>)}</ul>
          )},
          { key: "status", label: "Status de leitura", content: () => (
            <ul>{Object.entries(stats.statusCount || {}).map(([s, n]) => <li key={s}>{s}: {n}</li>)}</ul>
          )},
          { key: "autores", label: "Autores", content: () => (
            <ul>{Object.entries(stats.authorCount || {}).map(([a, n]) => <li key={a}>{a}: {n}</li>)}</ul>
          )},
          { key: "notas", label: "Notas", content: () => (
            <ul>
              <li>Média: {stats.meanRating.toFixed(2)}</li>
              <li>Mediana: {stats.medianRating.toFixed(2)}</li>
            </ul>
          )},
        ].map(({ key, label, content }) => (
          <details
            key={key}
            open={statsDetailsOpen[key]}
            onToggle={e => toggleStatsDetail(key, e.currentTarget.open)}
          >
            <summary>{label}</summary>
            {content()}
          </details>
        ))}
      </>
    )}
  </div>

  {/* Filters Column */}
  {!loading && !error && (
    <div className="column" style={{ flex: 0.75 }}>
      <button type="button" onClick={() => setAppliedFilters(filters)}>Apply Filters</button>
      <button type="button" onClick={resetFilters}>Reset Filters</button>
      <div className="spacer" />

      {[
        { key: "status", label: "Status de leitura", options: BOOK_READING_STATUSES },
        { key: "format", label: "Formato", options: BOOK_FORMATS },
        { key: "language", label: "Idioma", options: BOOK_LANGUAGES },
        { key: "categories", label: "Categoria", options: BOOK_CATEGORIES },
      ].map(({ key, label, options }) => (
        <details
          key={key}
          open={detailsOpen[key]}
          onToggle={e => toggleDetails(key, e.currentTarget.open)}
          style={{ marginBottom: "1rem" }}
        >
          <summary>{label}</summary>
          <FilterGroup
            label={label}
            keyName={key as keyof DashboardFilters}
            options={options.map(o => ({ label: o, value: o }))}
            filters={filters}
            setFilters={setFilters}
            withSelectAll
          />
        </details>
      ))}

      <details
        open={detailsOpen.authors}
        onToggle={e => toggleDetails("authors", e.currentTarget.open)}
        style={{ marginBottom: "1rem" }}
      >
        <summary>Autores</summary>
        <FilterGroup
          label="Autores"
          keyName="authors"
          options={availableAuthors.map(a => ({ label: a, value: a }))}
          filters={filters}
          setFilters={setFilters}
          withSelectAll
        />
      </details>

      <details
        open={detailsOpen.favorite}
        onToggle={e => toggleDetails("favorite", e.currentTarget.open)}
        style={{ marginBottom: "1rem" }}
      >
        <summary>Favoritos</summary>
        <FilterGroup
          label="Favoritos"
          keyName="favorite"
          type="radio"
          options={[
            { label: "Todos", value: undefined },
            { label: "Favoritos", value: true },
            { label: "Não favoritos", value: false },
          ]}
          filters={filters}
          setFilters={setFilters}
        />
      </details>
    </div>
  )}

</div>



  );
};

export default PersonalBooksDashboard;
