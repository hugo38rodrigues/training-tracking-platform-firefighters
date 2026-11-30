import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FC } from 'react'

import {
	getAgents,
	sendCancelStatusRegistation,
	sendDoneStatusRegistation,
	sendFailedStatusRegistation,
	type DashboardAgentProfil,
	type Rank,
	type RegistrationStatus,
} from '../api/Request'
import { AgentCard } from './components/AgentCard'
import { AgentProfileDialog } from './components/dialog/AgentProfileDialog'
import { RegisterDialog } from './components/dialog/RegisterDialog'

export type AgentStatusFilter = 'active' | 'archived' | 'all'

interface Props {
	rank: Rank | null
	search: string
	status: AgentStatusFilter
}

// Fonction pure : pas besoin de la recréer à chaque rendu
function normalize(text: string) {
	return text
		.normalize('NFD')
		.replace(/[\u0300-\u036f]/g, '')
		.toLowerCase()
}

export const ViewAgent: FC<Props> = ({ rank, search, status }) => {
	// TOUS les hooks avant le moindre return
	const queryClient = useQueryClient()
	const {
		data: agents = [],
		isPending,
		error,
	} = useQuery({ queryKey: ['agents'], queryFn: getAgents })
	const [profileAgent, setProfileAgent] = useState<DashboardAgentProfil | null>(null)
	const [registeringAgent, setRegisteringAgent] = useState<DashboardAgentProfil | null>(null)

	const statusMutation = useMutation({
		mutationFn: (variables: {
			registrationId: number
			matricule: number
			registrationLabel: RegistrationStatus
		}) => {
			switch (variables.registrationLabel) {
				case 'DONE':
					return sendDoneStatusRegistation(variables)
				case 'CANCEL':
					return sendCancelStatusRegistation(variables)
				case 'FAILED':
					return sendFailedStatusRegistation(variables)
				default:
					// Aucun autre statut ne doit arriver jusqu'ici
					return Promise.reject(new Error(`Statut non géré : ${variables.registrationLabel}`))
			}
		},
		// Recharge la liste : la ligne passe alors du select au badge
		onSuccess: () => queryClient.invalidateQueries({ queryKey: ['agents'] }),
	})

	const handleStatusChange = (
		registrationId: number,
		matricule: number,
		registrationLabel: RegistrationStatus,
	) => {
		statusMutation.mutate({ registrationId, matricule, registrationLabel })
	}

	if (isPending) return <p className="text-ink-muted">Chargement…</p>

	if (error) {
		return (
			<p
				role="alert"
				className="rounded-[10px] bg-[#FBE4E2] px-4 py-3 font-semibold text-[#9B2219]"
			>
				Impossible de charger les agents : {error.message}
			</p>
		)
	}

	const query = normalize(search.trim())

	const visibleAgents = agents.filter((agent) => {
		const matchesRank = rank === null || agent.rank === rank
		const matchesStatus =
			status === 'all' || (status === 'active' ? agent.isActive : !agent.isActive)
		const matchesSearch =
			query === '' ||
			normalize(agent.lastName).includes(query) ||
			normalize(agent.firstName).includes(query) ||
			String(agent.matricule).includes(query)

		return matchesRank && matchesStatus && matchesSearch
	})

	return (
		<>
			{visibleAgents.length === 0 ? (
				<p className="rounded-[10px] border border-dashed border-line-strong px-4 py-6 text-center text-ink-muted">
					Aucun agent ne correspond à ces filtres
				</p>
			) : (
				<div className="grid grid-cols-[repeat(auto-fill,minmax(300px,1fr))] gap-5">
					{visibleAgents.map((agent) => (
						<AgentCard
							key={agent.matricule}
							agent={agent}
							onViewProfile={setProfileAgent}
							onRegister={setRegisteringAgent}
							onStatusChange={handleStatusChange}
						/>
					))}
				</div>
			)}

			<AgentProfileDialog agent={profileAgent} onClose={() => setProfileAgent(null)} />
			<RegisterDialog agent={registeringAgent} onClose={() => setRegisteringAgent(null)} />
		</>
	)
}
