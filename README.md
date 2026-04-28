# SBNZ

## Automatizovana proizvodnja plastičnih kesa i džakova

### Članovi tima:

- Nikola Bandulaja SV74/2022

## Motivacija:

Industrija proizvodnje plastičnih kesa i džakova je visoko zavisna od precizne kontrole procesa i kvaliteta materijala. Operateri se oslanjaju na lično iskustvo pri podešavanju mašina, što dovodi do nekonzistentnog kvaliteta i povećanog škarta. Uvođenjem sistema baziranog na znanju moguće je formalizovati ekspertsko znanje u vidu pravila, čime se postiže automatizacija donošenja odluka i brža reakcija na anomalije.

Pravila i logika sistema zasnovani su na znanju prikupljenom od domenskog eksperta — vlasnika firme Lekso-Plast. Kroz razgovore sa ekspertom prikupljene su informacije o kompletnom proizvodnom procesu: od ekstruzije granulata, podešavanja temperatura, doziranja boja i aditiva, do specifičnosti konfekcioniranja različitih tipova proizvoda. Ovo znanje je formalizovano u vidu pravila koja čine bazu znanja sistema.

## Pregled problema:

Proizvodni pogon se sastoji od: 2 ekstrudera, 1 mašine za rolovanje džakova za smeće, 2 mašine za treger kese, 1 mašine za obične džakove i 1 mašine za kese za zamrzivač.

Ključni izazovi:

- Kontrola kvaliteta folije – debljina, čvrstoća i ravnomernost zavise od temperature, brzine i sirovine.
- Upravljanje recepturama – različiti proizvodi zahtevaju različite kombinacije granulata, boja i aditiva.
- Praćenje škarta i defekata – prepoznavanje loših varova, neravnomerne debljine ili pogrešnih dimenzija.
- Prediktivno održavanje – praćenje radnih sati, temperature ležajeva i vibracija.

## Metodologija rada:

### Ulazi u sistem:

- temperatura ekstrudera (više zona grejanja)
- brzina rotacije puža (RPM)
- debljina folije (ultrazvučni senzor)
- temperatura zavarivanja (seal bar)
- brzina mašine za konfekcioniranje (kesa/min)
- nivo granulata u levku (%)
- procenat boje i aditiva u mešavini
- status mašine (On/Off/Error/Maintenance)
- broj proizvedenih komada/rolni
- radni sati mašine od poslednjeg servisa
- temperatura ležajeva, vibracije, struja motora

### Izlazi iz sistema:

- grejači ekstrudera (po zonama)
- motor puža ekstrudera, valjci za izvlačenje
- seal bar (grejači za zavarivanje), nož za sečenje
- dozatori granulata, boje i aditiva
- ventilatori za hlađenje folije
- alarmni sistem (svetlosni i zvučni)

### Konteksti:

Predefinisani konteksti sa konfigurabilnim pragovima (min/max temperatura, debljina, brzina, nivo granulata, škart procenat):

- **DžakoviZaSmeće** – crna boja, deblja folija, bez aditiva
- **TregerKese** – HDPE, tanja folija, anti-slip aditiv
- **ObičniDžakovi** – prozirni ili obojeni, srednja debljina
- **KeseZaZamrzivač** – LDPE, anti-fog aditiv, tanka folija
- **Eco** – energetski štedljiv režim
- **Održavanje** – režim za servisiranje
- **Custom** – korisnički definisan

## Baza znanja:

**Legenda:** K – Kontekst; C[K](param) – vrednost iz konfiguracije konteksta; dispatch(event) – ispaljivanje eventa.

### Pravila za kontrolu kvaliteta:

```
when any(K) and C[K](max_temp_extruder_zona) < temp_extruder_zona
then reduceHeating(zona) and informUser() and dispatch(ExtruderTempTooHigh)

when any(K) and C[K](min_temp_extruder_zona) > temp_extruder_zona
then increaseHeating(zona) and informUser() and dispatch(ExtruderTempTooLow)

when any(K) and C[K](max_debljina_folije) < debljina_folije
then reduceExtruderSpeed() and informUser() and dispatch(FolijaPredebela)

when any(K) and C[K](min_debljina_folije) > debljina_folije
then increaseExtruderSpeed() and informUser() and dispatch(FolijaPretanka)

when any(K) and defectDetected(type == BAD_SEAL)
then stopMachine() and informUser() and dispatch(BadSealDetected)
```

### Pravila za sirovine:

```
when any(K) and C[K](min_nivo_granulat) > nivo_granulat
then informUser() and dispatch(GranulatLow)

when GranulatLow and nivo_granulat < 10
then stopExtruder() and alarmUser() and dispatch(GranulatCritical)
```

### Pravila za održavanje:

```
when any(K) and C[K](max_radni_sati_servis) < radni_sati_masina
then informUser() and dispatch(MaintenanceDue)

when any(K) and vibracije > max_vibracije
then stopMachine() and alarmUser() and dispatch(ExcessiveVibration)

when ExtruderTempTooHigh and ExcessiveVibration
then emergencyStop() and alarmUser() and dispatch(CriticalFailure)
```

## Forward Chaining:

**Lančana reakcija pri nestanku granulata:**

```
when any(K) and C[K](min_nivo_granulat) > nivo_granulat
then informUser() and dispatch(GranulatLow)
===========================
when GranulatLow and nivo_granulat < 10
then alarmUser() and dispatch(GranulatCritical)
===========================
when GranulatCritical
then stopExtruder() and dispatch(ExtruderStopped)
===========================
when ExtruderStopped and isConfectionMachineOn()
then stopConfectionMachine() and dispatch(ProductionLineStopped)
===========================
when ProductionLineStopped
then generateOrderRequest(granulat) and informManager()
```

## CEP (Complex Event Processing):

Senzori šalju vrednosti na nivou sekundi. Agregacija se vrši uz pomoć sum, average, min, max, count na nivou 5, 15, 30, 60 min, 8h i 24h. Rezultati manjih agregacija se ulančavaju u veće.

**Praćenje škart procenta:**

```
// Agregacija defekata na nivou 5 minuta
when $defects: accumulate(DefectEvent() over window:time(5m), $count: count(1), $count > 0)
and $total: accumulate(ProductionEvent() over window:time(5m), $totalCount: count(1))
then insert(SkartAggregate5min(procenat = $count / $totalCount * 100))

// Rastući trend škarta – 3 uzastopna prekoračenja
when $s1: SkartAggregate5min(procenat > C[K](max_skart_procenat))
and $s2: SkartAggregate5min(this after $s1, procenat > C[K](max_skart_procenat))
and $s3: SkartAggregate5min(this after $s2, procenat > C[K](max_skart_procenat))
then informUser() and dispatch(SkartTrendRising) and suggestMaintenance()
```

## Backward Chaining:

Sistem koristi rekurzivni backward chaining za utvrđivanje korenog uzroka detektovanog defekta. Agregirani podaci su organizovani u strukturu stabla: čvor predstavlja 24h agregaciju, a listovi 5min agregaciju. Kada se prijavi defekt na višem nivou agregacije, sistem rekurzivno prolazi kroz niže nivoe kako bi pronašao tačan vremenski period u kome je nastao problem.

**Rekurzivni query – pronalaženje perioda sa anomalijom:**

```
query findAnomalyPeriod(String $paramName, String $resolution, Double $threshold)
  // Bazni slučaj: 5min agregacija (list stabla)
  $agg: ValueAggregated(paramName == $paramName, resolution == "5min",
    aggregate.average > $threshold)
or
  // Rekurzivni slučaj: viša rezolucija sadrži anomaliju,
  // spusti se na nižu rezoluciju (child čvor)
  $parent: ValueAggregated(paramName == $paramName, resolution == $resolution,
    aggregate.average > $threshold)
  and $child: ValueAggregated(paramName == $paramName,
    resolution == getLowerResolution($resolution),
    timestamp >= $parent.startTime, timestamp <= $parent.endTime)
  and findAnomalyPeriod($paramName, getLowerResolution($resolution), $threshold;)
end
```

**Primer korišćenja:**

```
// Pronadji tačan 5min period u poslednjih 24h gde je temperatura bila previsoka
findAnomalyPeriod("temp_extruder_zona1", "24h", C[K](max_temp_extruder_zona);)
```

Na taj način, umesto pretrage svih 5-minutnih agregacija (288 zapisa za 24h), sistem rekurzivno sužava pretragu: 24h → 8h → 1h → 30min → 15min → 5min i brzo pronalazi tačan period sa anomalijom.

## Template – Proširivost pravila:

Korisnik može kreirati templejte koji definišu when i then delove pravila za specifičan tip proizvoda, bez poznavanja programskog jezika.

**Primer templejta za novi tip proizvoda:**

```
Template: "NoviProizvod"

Parameters:
- $minTemp: Number – min temperatura ekstrudera
- $maxTemp: Number – max temperatura ekstrudera
- $minDebljina: Number – min debljina folije (µm)
- $maxDebljina: Number – max debljina folije (µm)
- $bojaPct: Number – procenat boje
- $aditivTip: String – tip aditiva
- $aditivPct: Number – procenat aditiva

when:
  def $ctx = getContextIfActive($kontekst)
  curr_temperature - veće od $maxTemp
then:
  reduceHeating()
  informUser()
  with "poruka": "Temperatura prekoračena za {$kontekst}"
```

Korisnik kreira instancu templejta sa konkretnim parametrima i pravila se automatski primenjuju bez restartovanja sistema.
