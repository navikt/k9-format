package no.nav.k9.søknad.felles.personopplysninger;

import static no.nav.k9.søknad.TestUtils.feilInneholder;
import static no.nav.k9.søknad.TestUtils.okNorskIdentitetsnummer;
import static no.nav.k9.søknad.ytelse.psb.v1.ValiderUtil.verifyIngenFeil;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import no.nav.k9.søknad.JsonUtils;
import no.nav.k9.søknad.Søknad;
import no.nav.k9.søknad.TestValidator;
import no.nav.k9.søknad.felles.type.Periode;
import no.nav.k9.søknad.ytelse.psb.SøknadEksempel;
import no.nav.k9.søknad.ytelse.psb.YtelseEksempel;
import no.nav.k9.søknad.ytelse.psb.v1.PleiepengerSyktBarn;

class BarnTest {
    private static final TestValidator validator = new TestValidator();

    @Test
    public void barnKanIkkeVæreFødtIFremtiden() {
        var barn = new Barn()
                .medFødselsdato(LocalDate.now().plusMonths(2));

        var feil = validator.verifyHarFeil(barn);
        feilInneholder(feil, "fødselsdato", "ugyldigFødselsdato" , "Fødselsdato kan ikke være fremtidig");
    }

    @Test
    public void barnKanVæreFødtIFortiden() {
        var søknadsperiode = new Periode(LocalDate.now(), LocalDate.now().plusWeeks(3));
        var søknad = SøknadEksempel.søknad(YtelseEksempel.ytelseMedSøknadsperideOgArbeidstid(søknadsperiode));

        ((PleiepengerSyktBarn) søknad.getYtelse()).medBarn(new Barn().medFødselsdato(LocalDate.now().minusMonths(2)));
        verifyIngenFeil(søknad);
    }

    @Test
    public void barnKanVæreFødtIDag() {
        var søknadsperiode = new Periode(LocalDate.now(), LocalDate.now().plusWeeks(3));
        var søknad = SøknadEksempel.søknad(YtelseEksempel.ytelseMedSøknadsperideOgArbeidstid(søknadsperiode));

        ((PleiepengerSyktBarn) søknad.getYtelse()).medBarn(new Barn().medFødselsdato(LocalDate.now()));
        verifyIngenFeil(søknad);
    }

    @Test
    public void barnKanMangleFødselsdato() {
        var søknadsperiode = new Periode(LocalDate.now(), LocalDate.now().plusWeeks(3));
        var søknad = SøknadEksempel.søknad(YtelseEksempel.ytelseMedSøknadsperideOgArbeidstid(søknadsperiode));

        ((PleiepengerSyktBarn) søknad.getYtelse()).medBarn(new Barn()
                .medNorskIdentitetsnummer(okNorskIdentitetsnummer()));
        verifyIngenFeil(søknad);
    }

    @Test
    public void ukjentBarnErGyldigISøknad() {
        var søknadsperiode = new Periode(LocalDate.now(), LocalDate.now().plusWeeks(3));
        var søknad = SøknadEksempel.søknad(YtelseEksempel.ytelseMedSøknadsperideOgArbeidstid(søknadsperiode));

        ((PleiepengerSyktBarn) søknad.getYtelse()).medBarn(new Barn().medUkjentBarn());
        verifyIngenFeil(søknad);
    }

    @Test
    public void barnUtenIdentitetOgUtenUkjentErUgyldig() {
        var feil = validator.verifyHarFeil(new Barn());
        feilInneholder(feil, "ok", "påkrevd");
    }

    @Test
    public void ukjentBarnKanIkkeHaNorskIdentitetsnummer() {
        var barn = new Barn().medUkjentBarn().medNorskIdentitetsnummer(okNorskIdentitetsnummer());

        var feil = validator.verifyHarFeil(barn);
        feilInneholder(feil, "ukjentMedIdentitet", "ukjentMedIdentitet");
    }

    @Test
    public void ukjentBarnKanIkkeHaFødselsdato() {
        var barn = new Barn().medUkjentBarn().medFødselsdato(LocalDate.now().minusYears(1));

        var feil = validator.verifyHarFeil(barn);
        feilInneholder(feil, "ukjentMedIdentitet", "ukjentMedIdentitet");
    }

    @Test
    public void ukjentBarnOverleverJsonRundtur() {
        var søknadsperiode = new Periode(LocalDate.now(), LocalDate.now().plusWeeks(3));
        var søknad = SøknadEksempel.søknad(YtelseEksempel.ytelseMedSøknadsperideOgArbeidstid(søknadsperiode));
        ((PleiepengerSyktBarn) søknad.getYtelse()).medBarn(new Barn().medUkjentBarn());

        var json = JsonUtils.toString(søknad);
        var deserialisert = JsonUtils.fromString(json, Søknad.class);

        var barn = ((PleiepengerSyktBarn) deserialisert.getYtelse()).getBarn();
        assertThat(barn.isUkjent()).isTrue();
        assertThat(barn.getPersonIdent()).isNull();
        assertThat(barn.getFødselsdato()).isNull();
        verifyIngenFeil(deserialisert);
    }

    @Test
    public void ukjentPåvirkerLikhet() {
        assertThat(new Barn().medUkjentBarn()).isNotEqualTo(new Barn());
        assertThat(new Barn().medUkjentBarn()).isEqualTo(new Barn().medUkjentBarn());
    }

}