import type { DashboardRegistration, RegistrationStatus } from '@/api/Request'
import { Badge } from '@/components/ui/badge'
import {
	Select,
	SelectContent,
	SelectGroup,
	SelectItem,
	SelectLabel,
	SelectTrigger,
	SelectValue,
} from '@/components/ui/select'
import { formatDate, statusStyles } from '@/display'
import { cn } from '@/lib/utils'
import type { FC } from 'react'
import { pill } from './AgentCard'

interface RegistrationRowProps {
	registration: DashboardRegistration
	onStatusChange?: (registrationId: number, registrationLabel: RegistrationStatus) => void
}

export const RegistrationRow: FC<RegistrationRowProps> = ({ registration, onStatusChange }) => {
	const { endDate, startDate, name, status, id } = registration
	const isPendingActionTraining: boolean = status === 'PENDING_STATUS' ? true : false
	const POSSIBLE_STATUS: RegistrationStatus[] = ['DONE', 'CANCEL', 'FAILED']

	const statusItems = [
		{ label: 'Choisir un statut', value: null },
		...POSSIBLE_STATUS.map((s) => ({ label: statusStyles[s].label, value: s })),
	]

	return (
		<div className="flex items-center justify-between gap-3 rounded-[10px] border border-line px-3 py-2.5">
			<div className="min-w-0">
				<p className="text-sm font-semibold">{name}</p>
				<p className="text-[13px] text-ink-muted">
					{formatDate(startDate)} → {formatDate(endDate)}
				</p>
			</div>
			{isPendingActionTraining ? (
				<Select
					items={statusItems}
					onValueChange={(value) => {
						if (value) onStatusChange?.(id, value as RegistrationStatus)
					}}
				>
					<SelectTrigger className="w-full max-w-48">
						<SelectValue />
					</SelectTrigger>
					<SelectContent>
						<SelectGroup>
							<SelectLabel>Nouveaux </SelectLabel>
							{statusItems.map((item) => (
								<SelectItem key={item.value} value={item.value}>
									{item.label}
								</SelectItem>
							))}
						</SelectGroup>
					</SelectContent>
				</Select>
			) : (
				<Badge className={cn(pill, 'shrink-0', statusStyles[status].className)}>
					{statusStyles[status].label}
				</Badge>
			)}
		</div>
	)
}
