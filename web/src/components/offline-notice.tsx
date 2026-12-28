export function OfflineNotice() {
  return (
    <div className="rounded-2xl border border-pole/40 bg-pole/10 p-6 text-sm text-cream">
      <p className="font-medium">A agenda está fora do ar agora.</p>
      <p className="mt-1 text-muted">
        Não conseguimos falar com o servidor da barbearia. Tente de novo em alguns minutos.
      </p>
    </div>
  );
}
