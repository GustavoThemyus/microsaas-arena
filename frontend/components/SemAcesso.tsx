"use client";

import { useState } from "react";
import { KeyRound, TriangleAlert } from "lucide-react";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Card, CardSection } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { salvarToken } from "@/lib/api";

/**
 * Aparece quando o aparelho não tem o token da demo. No iPhone o app instalado na tela inicial não enxerga o que o
 * Safari salvou, então é preciso colar o link aqui uma vez.
 */
export default function SemAcesso() {
  const [texto, setTexto] = useState("");
  const [invalido, setInvalido] = useState(false);

  function entrar(e: React.FormEvent) {
    e.preventDefault();
    if (salvarToken(texto)) window.location.reload();
    else setInvalido(true);
  }

  return (
    <Card className="mt-14 divide-y">
      <CardSection className="flex flex-col items-center gap-2 text-center">
        <div className="flex size-12 items-center justify-center rounded-full bg-accent">
          <KeyRound className="size-6" aria-hidden />
        </div>
        <h1 className="font-bold">Cole o link da demonstração</h1>
        <p className="text-sm text-muted-foreground">
          Este aparelho ainda não tem acesso, ou o link mudou. Só é preciso fazer isso uma vez.
        </p>
      </CardSection>
      <CardSection>
        <form onSubmit={entrar} className="space-y-3">
          <Input
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
            placeholder="Link ou código de acesso"
            aria-label="Link ou código de acesso"
            autoComplete="off"
            autoCapitalize="none"
            spellCheck={false}
          />
          <Button type="submit" size="lg" className="w-full" disabled={!texto.trim()}>
            Entrar
          </Button>
          {invalido && (
            <Alert variant="destructive">
              <TriangleAlert aria-hidden />
              <AlertDescription>Esse link não tem o código de acesso.</AlertDescription>
            </Alert>
          )}
        </form>
      </CardSection>
    </Card>
  );
}
