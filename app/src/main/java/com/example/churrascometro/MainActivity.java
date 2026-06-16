package com.example.churrascometro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

/**
 * Tela inicial — monta o "evento": convidados, churrasco e o que incluir.
 * A curadoria fina dos cortes acontece na tela de resultado, direto na lista.
 */
public class MainActivity extends AppCompatActivity {

    private EditText inputAdultos, inputCriancas;
    private Spinner spinnerTipo;
    private Slider sliderDuracao, sliderAlcool;
    private TextView labelDuracao, labelAlcool;
    private MaterialSwitch switchOsso;
    private Chip chipCerveja, chipRefri, chipSuco, chipVinho, chipAcomp;

    private static final String[] TIPOS = {
            "Tradicional", "Premium", "Econômico", "Completo (com acompanhamentos)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        inputAdultos = findViewById(R.id.inputAdultos);
        inputCriancas = findViewById(R.id.inputCriancas);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        sliderDuracao = findViewById(R.id.sliderDuracao);
        sliderAlcool = findViewById(R.id.sliderAlcool);
        labelDuracao = findViewById(R.id.labelDuracao);
        labelAlcool = findViewById(R.id.labelAlcool);
        switchOsso = findViewById(R.id.switchOsso);
        chipCerveja = findViewById(R.id.chipCerveja);
        chipRefri = findViewById(R.id.chipRefri);
        chipSuco = findViewById(R.id.chipSuco);
        chipVinho = findViewById(R.id.chipVinho);
        chipAcomp = findViewById(R.id.chipAcomp);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, TIPOS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(adapter);

        sliderDuracao.addOnChangeListener((s, value, fromUser) ->
                labelDuracao.setText("⏱️ Duração: " + (int) value + " h"));
        sliderAlcool.addOnChangeListener((s, value, fromUser) ->
                labelAlcool.setText("🍺 Adultos que bebem álcool: " + (int) value + "%"));

        // "Completo" já sugere acompanhamentos.
        spinnerTipo.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int pos, long id) {
                if (TIPOS[pos].startsWith("Completo")) chipAcomp.setChecked(true);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });

        MaterialButton btn = findViewById(R.id.btnCalcular);
        btn.setOnClickListener(v -> abrirResultado());
    }

    private void abrirResultado() {
        Intent it = new Intent(this, ResultActivity.class);
        it.putExtra(ResultActivity.EXTRA_ADULTOS, lerInt(inputAdultos, 0));
        it.putExtra(ResultActivity.EXTRA_CRIANCAS, lerInt(inputCriancas, 0));
        it.putExtra(ResultActivity.EXTRA_DURACAO, (int) sliderDuracao.getValue());
        it.putExtra(ResultActivity.EXTRA_TIPO, (String) spinnerTipo.getSelectedItem());
        it.putExtra(ResultActivity.EXTRA_OSSO, switchOsso.isChecked());
        it.putExtra(ResultActivity.EXTRA_ALCOOL, (int) sliderAlcool.getValue());
        it.putExtra(ResultActivity.EXTRA_CERVEJA, chipCerveja.isChecked());
        it.putExtra(ResultActivity.EXTRA_REFRI, chipRefri.isChecked());
        it.putExtra(ResultActivity.EXTRA_SUCO, chipSuco.isChecked());
        it.putExtra(ResultActivity.EXTRA_VINHO, chipVinho.isChecked());
        it.putExtra(ResultActivity.EXTRA_ACOMPANHAMENTOS, chipAcomp.isChecked());
        startActivity(it);
    }

    private int lerInt(EditText e, int padrao) {
        String s = e.getText() == null ? "" : e.getText().toString().trim();
        if (TextUtils.isEmpty(s)) return padrao;
        try {
            return Math.max(0, Integer.parseInt(s));
        } catch (NumberFormatException ex) {
            return padrao;
        }
    }
}
