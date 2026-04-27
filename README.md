# SBNZ

## Automatizovana proizvodnja plastičnih kesa i džakova

### Članovi tima:

- Nikola Bandulaja SV74/2022

## Motivacija:

Industrija proizvodnje plastičnih kesa i džakova je visoko zavisna od precizne kontrole procesa, kvaliteta materijala i optimizacije proizvodnih parametara. U praksi, operateri se oslanjaju na lično iskustvo pri podešavanju mašina, što dovodi do nekonzistentnog kvaliteta proizvoda, povećanog škarta i neoptimalnog utroška sirovina. Uvođenjem sistema baziranog na znanju, moguće je formalizovati ekspertsko znanje u vidu pravila, čime se postiže automatizacija donošenja odluka, brža reakcija na anomalije u procesu i ukupno povećanje efikasnosti proizvodnje.

Sistem obuhvata kompletan proizvodni ciklus – od ekstruzije granulata i formiranja folije, preko sečenja i zavarivanja, do pakovanja gotovih proizvoda. Poseban akcenat stavljen je na praćenje kvaliteta u realnom vremenu, upravljanje recepturama za različite tipove proizvoda i prediktivno održavanje mašina.

Pravila i logika sistema nisu osmišljeni samostalno, već su zasnovani na znanju prikupljenom od domenskog eksperta — vlasnika firme Lekso-Plast. Kroz razgovore sa ekspertom prikupljene su informacije o kompletnom proizvodnom procesu: od ekstruzije granulata, podešavanja temperatura po zonama ekstrudera, doziranja boja i aditiva, pa do specifičnosti konfekcioniranja različitih tipova proizvoda (treger kese, džakovi za smeće, kese za zamrzivač, obični džakovi). Ekspert je podelio znanje o tome kako se prepoznaju defekti u proizvodnji, koji parametri utiču na kvalitet folije, kada je potrebno zaustaviti mašinu, kako se vrši sinhronizacija ekstrudera sa mašinama za sečenje i zavarivanje, kao i o recepturama za različite tipove proizvoda. Ovo znanje je formalizovano u vidu pravila koja čine bazu znanja sistema.

## Pregled problema:

Proizvodni pogon se sastoji od sledećih mašina: 2 ekstrudera za proizvodnju folije, 1 mašina za rolovanje džakova za smeće, 2 mašine za proizvodnju treger kesa, 1 mašina za obične džakove i 1 mašina za kese za zamrzivač. Svaka od ovih mašina ima specifične parametre rada koji moraju biti usklađeni sa tipom proizvoda koji se proizvodi.

Ključni izazovi u proizvodnom procesu su:

- Kontrola kvaliteta folije – debljina, prozirnost, čvrstoća i ravnomernost filma zavise od temperature ekstrudera, brzine izvlačenja i kvaliteta sirovine.
- Upravljanje recepturama – različiti proizvodi zahtevaju različite kombinacije granulata, boja i aditiva (UV stabilizatori, anti-slip, anti-static, anti-fog za kese za zamrzivač).
- Sinhronizacija ekstrudera i mašina za konfekcioniranje – brzina ekstruzije mora biti usklađena sa kapacitetom mašina za sečenje i zavarivanje.
- Praćenje škarta i defekata – automatsko prepoznavanje loših varova, neravnomerne debljine ili pogrešnih dimenzija.
- Prediktivno održavanje – praćenje radnih sati, temperature ležajeva, vibracija i drugih parametara radi pravovremene zamene delova.
- Upravljanje zalihama sirovina – praćenje nivoa granulata u silosima/levkovima, praćenje utroška boja i aditiva, pravovremeno naručivanje.

Postojeća rešenja su uglavnom SCADA sistemi koji prikupljaju podatke ali nemaju ugrađenu inteligenciju za donošenje odluka. Cilj ovog sistema je da poveže senzorske podatke sa bazom znanja i pravilima kako bi se postigla automatizovana kontrola kvaliteta, optimizacija procesa i prediktivno održavanje.

## Metodologija rada:

Sistem ima dva tipa korisnika:

#### Operater

Operater upravlja mašinama, unosi parametre proizvodnje, prati rad mašina u realnom vremenu, reaguje na alarme i obaveštenja sistema. Operater može menjati recepture i podešavati pragove za alarme u okviru dozvoljenih granica.

#### Menadžer proizvodnje

Menadžer ima uvid u izveštaje o proizvodnji, kvalitetu, škart procentu, utrošku sirovina i statusu održavanja. Može definisati nove recepture, konfiguracije konteksta i templejte pravila.

### Ulazi u sistem:

Od senzora i mašina očekivani su sledeći parametri:

- temperatura ekstrudera (više zona grejanja po ekstruderu)
- brzina rotacije puža ekstrudera (RPM)
- pritisak u glavi ekstrudera
- debljina folije (merena ultrazvučnim senzorom)
- širina folije
- brzina izvlačenja folije (m/min)
- temperatura zavarivanja (seal bar temperatura)
- brzina mašine za konfekcioniranje (kesa/min)
- nivo granulata u levku/silosu (%)
- količina utrošenog granulata (kg)
- procenat boje u mešavini
- procenat aditiva u mešavini
- temperatura ambijenta u pogonu
- vlažnost vazduha u pogonu
- status mašine (On/Off/Error/Maintenance)
- broj proizvedenih komada/rolni
- težina rolne (kg)
- radni sati mašine od poslednjeg servisa
- temperatura ležajeva mašine
- vibracije mašine
- jačina struje motora

### Izlazi iz sistema (upravljivi uređaji):

- grejači ekstrudera (po zonama)
- motor puža ekstrudera
- valjci za izvlačenje folije
- seal bar (grejači za zavarivanje)
- nož za sečenje
- dozatori granulata
- dozatori boje
- dozatori aditiva
- ventilatori za hlađenje folije
- motor namotavanja rolne
- transportna traka
- alarmni sistem (svetlosni i zvučni)

### Konteksti:

Kako bi sistem bio upotrebljiv za različite proizvode i uslove, uveden je koncept konteksta koji predstavlja određenu konfiguraciju sistema. Kontekst može biti ručno ili automatski aktiviran. Sledeći parametri se mogu konfigurisati za određeni kontekst:

- min/max temperatura ekstrudera (po zonama)
- min/max brzina puža (RPM)
- min/max debljina folije (µm)
- min/max širina folije (mm)
- min/max temperatura zavarivanja
- min/max brzina mašine (komada/min)
- min/max nivo granulata (%)
- očekivani procenat boje
- očekivani procenat aditiva
- max škart procenat
- max radni sati do servisa

Predefinisani konteksti:

- **DžakoviZaSmeće** – konfiguracija za rolovanje džakova za smeće (crna boja, deblja folija, bez aditiva)
- **TregerKese** – konfiguracija za treger kese (HDPE granulat, tanja folija, anti-slip aditiv)
- **ObičniDžakovi** – konfiguracija za obične džakove (prozirni ili obojeni, srednja debljina)
- **KeseZaZamrzivač** – konfiguracija za kese za zamrzivač (LDPE, anti-fog aditiv, tanka folija, visoka prozirnost)
- **Eco** – energetski štedljiv režim za noćnu smenu ili smanjenu proizvodnju
- **Održavanje** – režim za period održavanja mašina
- **Custom** – korisnički definisan kontekst

## Baza znanja:

**Legenda:**

- K – Kontekst
- C – Konfiguracija, [K] jedna definicija za specifičan kontekst K
- C[K](parametar) – vrednost parametra iz konfiguracije konteksta
- naziv() u when delu – drools query funkcija
- naziv() u then delu – akcija
- dispatch(eventName) – ispaljivanje eventa

### Pomoćna pravila:

```
when ValueReceived
then insert ValueReceivedCopy, delete ValueReceived

priority small
when ValueReceivedCopy
then delete ValueReceivedCopy, change State

priority small
when StatusReceived
then delete StatusReceived, change State
```

### Pravila vezana za kvalitet folije:

```
// Temperatura ekstrudera previsoka
when any(K) and C[K](max_temp_extruder_zona) < temp_extruder_zona
then reduceHeating(zona) and informUser() and dispatch(ExtruderTempTooHigh)

// Temperatura ekstrudera preniska
when any(K) and C[K](min_temp_extruder_zona) > temp_extruder_zona
then increaseHeating(zona) and informUser() and dispatch(ExtruderTempTooLow)

// Debljina folije van opsega
when any(K) and C[K](max_debljina_folije) < debljina_folije
then reduceExtruderSpeed() and informUser() and dispatch(FolijaPredebela)

when any(K) and C[K](min_debljina_folije) > debljina_folije
then increaseExtruderSpeed() and informUser() and dispatch(FolijaPretanka)

// Brzina puža neusklađena sa mašinom za konfekcioniranje
when any(K) and extruderSpeed() > confectionMachineCapacity() * 1.2
then reduceExtruderSpeed() and informUser() and dispatch(SpeedMismatch)
```

### Pravila vezana za zavarivanje:

```
// Temperatura zavarivanja van opsega
when any(K) and C[K](max_temp_seal) < temp_seal
then reduceSealTemp() and informUser() and dispatch(SealTempTooHigh)

when any(K) and C[K](min_temp_seal) > temp_seal
then increaseSealTemp() and informUser() and dispatch(SealTempTooLow)

// Loš var detektovan
when any(K) and defectDetected(type == BAD_SEAL)
then stopMachine() and informUser() and dispatch(BadSealDetected)
```

### Pravila vezana za sirovine:

```
// Nivo granulata nizak
when any(K) and C[K](min_nivo_granulat) > nivo_granulat
then informUser() and dispatch(GranulatLow)

// Nivo granulata kritično nizak
when GranulatLow and nivo_granulat < 10
then stopExtruder() and alarmUser() and dispatch(GranulatCritical)

// Procenat boje van tolerancije
when any(K) and abs(C[K](expected_boja_procenat) - curr_boja_procenat) > tolerancija_boja
then adjustColorDosing() and informUser() and dispatch(ColorMismatch)

// Procenat aditiva van tolerancije
when any(K) and abs(C[K](expected_aditiv_procenat) - curr_aditiv_procenat) > tolerancija_aditiv
then adjustAdditiveDosing() and informUser() and dispatch(AdditiveMismatch)
```

### Pravila vezana za održavanje:

```
// Radni sati prekoračeni
when any(K) and C[K](max_radni_sati_servis) < radni_sati_masina
then informUser() and dispatch(MaintenanceDue)

// Temperatura ležaja previsoka
when any(K) and temp_lezaj > max_temp_lezaj
then reduceMachineSpeed() and informUser() and dispatch(BearingOverheat)

// Vibracije previsoke
when any(K) and vibracije > max_vibracije
then stopMachine() and alarmUser() and dispatch(ExcessiveVibration)

// Struja motora previsoka
when any(K) and struja_motor > max_struja_motor
then reduceMachineSpeed() and informUser() and dispatch(MotorOverload)
```

### Pravila za bezbednost:

```
when ExtruderTempTooHigh and BearingOverheat
then emergencyStop() and alarmUser() and dispatch(CriticalOverheat)

when ExcessiveVibration and MotorOverload
then emergencyStop() and alarmUser() and dispatch(MechanicalFailure)

when K == Održavanje and machineStatusChanged(to=ON)
then stopMachine() and informUser()
```

## Kompleksna pravila:

### Forward Chaining:

**Primer 1: Detekcija i dijagnostika problema sa kvalitetom folije**

```
// Korak 1: Detekcija neravnomerne debljine
when any(K) and C[K](max_debljina_folije) < debljina_folije
then informUser() and dispatch(FolijaPredebela)

// Korak 2: Provera temperature ekstrudera
when FolijaPredebela and C[K](min_temp_extruder_zona) > temp_extruder_zona
then increaseHeating(zona) and dispatch(TempKorekcija)

// Korak 3: Ako je temperatura OK, provera brzine
when FolijaPredebela and !TempKorekcija and extruderSpeed() < C[K](min_brzina_puz)
then increaseExtruderSpeed() and dispatch(SpeedKorekcija)

// Korak 4: Ako nijedan parametar nije uzrok, problem sa sirovinom
when FolijaPredebela and !TempKorekcija and !SpeedKorekcija
then stopExtruder() and alarmUser() and dispatch(SirovinaDefekt)
```

===========================

**Primer 2: Lančana reakcija pri nestanku granulata**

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

### CEP (Complex Event Processing) – Agregacija podataka:

Podaci sa senzora pristižu kao događaji u realnom vremenu. Senzori šalju vrednosti na nivou sekundi (temperatura, debljina folije, brzina). Ovakva količina podataka nije pogodna za statističku analizu pa se vrši agregacija.

Događaje agregiramo uz pomoć sum, average, min, max, count funkcija na nivou 5, 15, 30, 60 minuta, 1 smene (8h) i 24h. Rezultati petominutnih agregacija se koriste za 15-minutne i tako ulančano.

**CEP Primer – Praćenje škart procenta:**

```
// Agregacija defekata na nivou 5 minuta
when $defects: accumulate(DefectEvent() over window:time(5m), $count: count(1), $count > 0)
and $total: accumulate(ProductionEvent() over window:time(5m), $totalCount: count(1))
then insert(SkartAggregate5min(procenat = $count / $totalCount * 100))

// Praćenje trenda škarta
when $s1: SkartAggregate5min(procenat > C[K](max_skart_procenat))
and $s2: SkartAggregate5min(this after $s1, procenat > C[K](max_skart_procenat))
and $s3: SkartAggregate5min(this after $s2, procenat > C[K](max_skart_procenat))
then informUser() and dispatch(SkartTrendRising) and suggestMaintenance()
```

**CEP Primer – Praćenje energetske efikasnosti:**

```
when $energy: accumulate(EnergyEvent() over window:time(60m), $totalKwh: sum(kwh))
and $production: accumulate(ProductionEvent() over window:time(60m), $totalKg: sum(weight))
then insert(EnergyEfficiency60min(kwhPerKg = $totalKwh / $totalKg))

when $e: EnergyEfficiency60min(kwhPerKg > expectedKwhPerKg * 1.3)
then informManager() and dispatch(LowEnergyEfficiency)
```

### Backward Chaining – Dijagnostika defekata:

Sistem koristi backward chaining za utvrđivanje korenog uzroka detektovanog defekta. Kada se prijavi defekt, sistem retrospektivno analizira podatke senzora da bi utvrdio uzrok.

**Primer – Dijagnostika lošeg vara:**

```
query isDefectCausedByTemperature(DefectEvent $defect)
  SealTempTooLow(timestamp after $defect.timestamp - 5min, timestamp before $defect.timestamp)
  or SealTempTooHigh(timestamp after $defect.timestamp - 5min, timestamp before $defect.timestamp)
end

query isDefectCausedByFilmQuality(DefectEvent $defect)
  FolijaPredebela(timestamp after $defect.timestamp - 10min, timestamp before $defect.timestamp)
  or FolijaPretanka(timestamp after $defect.timestamp - 10min, timestamp before $defect.timestamp)
end

query isDefectCausedByMaterial(DefectEvent $defect)
  ColorMismatch(timestamp after $defect.timestamp - 15min, timestamp before $defect.timestamp)
  or AdditiveMismatch(timestamp after $defect.timestamp - 15min, timestamp before $defect.timestamp)
end
```

Na osnovu rezultata query-ja, sistem gradi dijagnostičko stablo i prikazuje operateru verovatni uzrok defekta, zajedno sa preporučenim korektivnim akcijama.

**Primer – Određivanje optimalnog perioda za održavanje:**

```
query findOptimalMaintenanceWindow()
  $agg: ValueAggregated(paramName == 'production_count', resolution == '8h')
  $energy: ValueAggregated(paramName == 'energy_kwh', resolution == '8h',
    timestamp == $agg.timestamp)
  eval($agg.aggregate.count < minProductionThreshold
    && $energy.aggregate.sum < minEnergyThreshold)
end
```

### Query – Izveštaji:

Sistem sadrži tri vrste izveštaja:

- Normal izveštaj – filtrira podatke po rezoluciji, vremenskom periodu, tipu mašine i parametru. Prikazuje agregirane podatke za zadati opseg.
- Izveštaj po smenama – prikazuje proizvodnju, škart, utrošak sirovina i energije po smenama, omogućavajući poređenje performansi.
- MaxPeriod izveštaj – pronalazi najduže periode u kojima su svi parametri bili unutar dozvoljenih opsega (optimalni periodi rada). Koristi se za identifikaciju najboljih konfiguracija.

### Template – Proširivost pravila:

Sistem omogućava korisniku da definiše nove recepture i pravila bez potrebe za poznavanjem programskog jezika. Korisnik može kreirati templejte koji definišu when i then delove pravila za specifičan tip proizvoda.

**Primer templejta za novi tip proizvoda:**

```
Template: "NoviProizvod"

Parameters:
- $minTemp: Number – minimalna temperatura ekstrudera
- $maxTemp: Number – maksimalna temperatura ekstrudera
- $minDebljina: Number – minimalna debljina folije (µm)
- $maxDebljina: Number – maksimalna debljina folije (µm)
- $bojaPct: Number – očekivani procenat boje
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

Korisnik kreira instancu templejta sa konkretnim parametrima (npr. za specifičan proizvod po narudžbi kupca) i pravila se automatski primenjuju bez restartovanja sistema.

### Domenski specifični jezik (DSL):

U nastavku je naveden deo sintakse DSL-a prilagođene za proizvodni kontekst:

- `{machine} has (doesn't have) status {status}`
- `in the last {time[ms]} {event} has occurred / has not occurred`
- `def $param={event} has occurred`
- `{event1} or {event2} have occurred`
- `are|is|has|aren't|isn't|hasn't {query}`
- `def $contextParam=getContextIfActive({context})`
- `def $param=C[$contextParam][(max|min|expected)_(eg. temp_extruder, debljina_folije)]`
- `curr_(eg. temp_extruder, debljina_folije, nivo_granulat) - manje/veće od {param}`
- `informUser() with "{param}": "{value}"`
