import React, { useEffect, useMemo, useState } from 'react'

type BeneficiaryType = 'PHYSIQUE' | 'MORALE'

type Beneficiary = {
  id: number
  nom: string
  prenom: string
  rib: string
  type: BeneficiaryType
}

type TransferType = 'NORMAL' | 'INSTANTANE'

type Transfer = {
  id: number
  beneficiaryId: number
  sourceRib: string
  montant: number
  description: string
  dateVirement: string
  type: TransferType
}

async function apiGet<T>(path: string): Promise<T> {
  const res = await fetch(path)
  if (!res.ok) throw new Error(`${res.status} ${res.statusText}`)
  return res.json() as Promise<T>
}

async function apiPost<T>(path: string, body: unknown): Promise<T> {
  const res = await fetch(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  })
  if (!res.ok) throw new Error(`${res.status} ${res.statusText}`)
  return res.json() as Promise<T>
}

export default function App() {
  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[]>([])
  const [transfers, setTransfers] = useState<Transfer[]>([])
  const [error, setError] = useState<string | null>(null)

  const [bNom, setBNom] = useState('')
  const [bPrenom, setBPrenom] = useState('')
  const [bRib, setBRib] = useState('')
  const [bType, setBType] = useState<BeneficiaryType>('PHYSIQUE')

  const [tBeneficiaryId, setTBeneficiaryId] = useState<number>(0)
  const [tSourceRib, setTSourceRib] = useState('')
  const [tMontant, setTMontant] = useState<number>(0)
  const [tDescription, setTDescription] = useState('')
  const [tType, setTType] = useState<TransferType>('NORMAL')

  const beneficiaryOptions = useMemo(() => beneficiaries.map(b => ({ id: b.id, label: `${b.prenom} ${b.nom} (#${b.id})` })), [beneficiaries])

  async function refreshAll() {
    setError(null)
    try {
      const [b, v] = await Promise.all([
        apiGet<Beneficiary[]>('/api/beneficiaires'),
        apiGet<Transfer[]>('/api/virements')
      ])
      setBeneficiaries(b)
      setTransfers(v)
      if (b.length > 0 && tBeneficiaryId === 0) setTBeneficiaryId(b[0].id)
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e))
    }
  }

  useEffect(() => {
    void refreshAll()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function createBeneficiary(e: React.FormEvent) {
    e.preventDefault()
    setError(null)
    try {
      await apiPost<Beneficiary>('/api/beneficiaires', { nom: bNom, prenom: bPrenom, rib: bRib, type: bType })
      setBNom(''); setBPrenom(''); setBRib('')
      await refreshAll()
    } catch (e2) {
      setError(e2 instanceof Error ? e2.message : String(e2))
    }
  }

  async function createTransfer(e: React.FormEvent) {
    e.preventDefault()
    setError(null)
    try {
      await apiPost<Transfer>('/api/virements', {
        beneficiaryId: tBeneficiaryId,
        sourceRib: tSourceRib,
        montant: tMontant,
        description: tDescription,
        type: tType
      })
      setTSourceRib(''); setTMontant(0); setTDescription('')
      await refreshAll()
    } catch (e2) {
      setError(e2 instanceof Error ? e2.message : String(e2))
    }
  }

  return (
    <div style={{ maxWidth: 980, margin: '24px auto', fontFamily: 'system-ui, sans-serif' }}>
      <h1>Bank POC</h1>
      <p>API via Gateway: <code>http://localhost:8080</code> (proxy Vite sur <code>/api</code>)</p>

      {error && (
        <div style={{ background: '#fee', border: '1px solid #f99', padding: 12, marginBottom: 16 }}>
          <strong>Erreur:</strong> {error}
        </div>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
        <section>
          <h2>Bénéficiaires</h2>
          <form onSubmit={createBeneficiary} style={{ display: 'grid', gap: 8, marginBottom: 12 }}>
            <input placeholder="Nom" value={bNom} onChange={e => setBNom(e.target.value)} required />
            <input placeholder="Prénom" value={bPrenom} onChange={e => setBPrenom(e.target.value)} required />
            <input placeholder="RIB" value={bRib} onChange={e => setBRib(e.target.value)} required />
            <select value={bType} onChange={e => setBType(e.target.value as BeneficiaryType)}>
              <option value="PHYSIQUE">Physique</option>
              <option value="MORALE">Morale</option>
            </select>
            <button type="submit">Créer</button>
          </form>

          <button onClick={() => void refreshAll()}>Rafraîchir</button>
          <ul>
            {beneficiaries.map(b => (
              <li key={b.id}>
                #{b.id} — {b.prenom} {b.nom} — {b.type} — {b.rib}
              </li>
            ))}
          </ul>
        </section>

        <section>
          <h2>Virements</h2>
          <form onSubmit={createTransfer} style={{ display: 'grid', gap: 8, marginBottom: 12 }}>
            <select value={tBeneficiaryId} onChange={e => setTBeneficiaryId(Number(e.target.value))}>
              {beneficiaryOptions.length === 0 ? (
                <option value={0}>Créer un bénéficiaire d'abord</option>
              ) : (
                beneficiaryOptions.map(o => (
                  <option key={o.id} value={o.id}>{o.label}</option>
                ))
              )}
            </select>
            <input placeholder="RIB source" value={tSourceRib} onChange={e => setTSourceRib(e.target.value)} required />
            <input type="number" step="0.01" placeholder="Montant" value={tMontant} onChange={e => setTMontant(Number(e.target.value))} required />
            <input placeholder="Description" value={tDescription} onChange={e => setTDescription(e.target.value)} required />
            <select value={tType} onChange={e => setTType(e.target.value as TransferType)}>
              <option value="NORMAL">Normal</option>
              <option value="INSTANTANE">Instantané</option>
            </select>
            <button type="submit" disabled={beneficiaryOptions.length === 0}>Créer</button>
          </form>

          <button onClick={() => void refreshAll()}>Rafraîchir</button>
          <ul>
            {transfers.map(t => (
              <li key={t.id}>
                #{t.id} — beneficiaryId={t.beneficiaryId} — {t.montant} — {t.type}
              </li>
            ))}
          </ul>
        </section>
      </div>

      <hr style={{ margin: '24px 0' }} />
      <p>
        Swagger:
        {' '}
        <a href="http://localhost:8081/swagger-ui.html" target="_blank" rel="noreferrer">beneficiary-service</a>
        {' | '}
        <a href="http://localhost:8082/swagger-ui.html" target="_blank" rel="noreferrer">virement-service</a>
        {' | '}
        <a href="http://localhost:8083/swagger-ui.html" target="_blank" rel="noreferrer">chat-bot-service</a>
      </p>
    </div>
  )
}
