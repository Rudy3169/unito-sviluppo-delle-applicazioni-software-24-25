package catering.businesslogic;

public class VacationTest {

    /*
    
Creazione vacanze valida

Su contratto PERMANENT.

Con start_date < end_date.

Vincoli logici

Creazione vacanze su contratto OCCASIONAL → deve fallire.

Creazione vacanze con start_date > end_date → deve fallire.

Creazione vacanze sovrapposte per lo stesso contratto → da decidere se ammesse o vietate (regola di business).

Gestione stato

Verifica che lo stato default sia PENDING.

Cambiare stato in ACCEPTED o REJECTED.

Tentare di impostare stato non valido → deve fallire.

Eliminazione vacanze

Eliminazione singola → scompare solo quella vacanza.

Eliminazione contratto → tutte le vacanze collegate spariscono.

    */

}




/*
Test di persistenza

Verifica che dopo inserimento i dati siano effettivamente salvati in DB.

Verifica che dopo eliminazione non ci siano record orfani (contratti senza staff member, vacanze senza contratto).

Test di integrità referenziale

Controllare che i vincoli FK vengano rispettati (es. contract_id di una vacanza deve esistere).

Test di performance base

Creare ed eliminare molti staff member/contratti/vacanze in loop → verificare che non ci siano memory leak o lentezza eccessiva.

Test di consistenza

Verificare che non si possano inserire dati incoerenti (es. ferie accettate oltre la durata del contratto).
*/