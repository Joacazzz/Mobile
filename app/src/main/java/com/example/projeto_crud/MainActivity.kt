package com.example.projeto_crud

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.InputBinding
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.projeto_crud.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityMainBinding
    private lateinit var bd : DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //configuração view binding até ----
        binding = ActivityMainBinding.inflate(layoutInflater)
        bd = DatabaseHandler(this)

        enableEdgeToEdge()
        setContentView(binding.main)
        //aquí----

        binding.etDatacadastro.setText( obterDataAtual())

        binding.btSalvar.setOnClickListener {
            if (binding.etNome.text.toString() != ""){
                val age = Agenda(
                    0,
                    binding.etNome.text.toString(),
                    binding.etTelefone.text.toString(),
                    binding.etEmail.text.toString(),
                    binding.etDatacadastro.text.toString(),
                )
                bd.incluirAgenda(age)
                limpar()
            }
            else{
                Toast.makeText(this, "Preencha o campo Nome", Toast.LENGTH_LONG).show()
            }
        }

        binding.btEditar.setOnClickListener {
            if (binding.etNome.text.toString() != ""){
                val age = Agenda(
                    binding.etId.text.toString().toInt(),
                    binding.etNome.text.toString(),
                    binding.etTelefone.text.toString(),
                    binding.etEmail.text.toString(),
                    binding.etDatacadastro.text.toString(),
                )
                bd.alterarAgenda(age)
                limpar()
            }
            else{
                Toast.makeText(this, "Selecione um item", Toast.LENGTH_LONG).show()
            }
        }

        binding.btExcluir.setOnClickListener {
            if (binding.etNome.text.toString() != ""){
                AlertDialog.Builder(this)
                    .setTitle("Confirmação de Exclusão")
                    .setMessage("Deseja realmente excluir este registro?")
                    .setCancelable(false) //Evita que feche ao clicar fora (não sei se funciona clicando em back)
                    .setPositiveButton("Sim"){ dialog, which ->
                        excluir()
                        limpar()
                        Toast.makeText(this, "Item excluído!", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Não"){ dialog, which ->
                       dialog.dismiss()
                    }
                    .show()
            }
            else{
                Toast.makeText(this, "Selecione um cliente", Toast.LENGTH_LONG).show()
            }
        }

        binding.btConsultarPorId.setOnClickListener {
            if (binding.etId.text.toString() != "") {
                val age: Agenda?
                age = bd.pesquisar(binding.etId.text.toString().toInt())
                if (age != null) {
                    binding.etNome.setText(age.nome)
                    binding.etTelefone.setText(age.telefone)
                    binding.etEmail.setText(age.email)
                    binding.etDatacadastro.setText(age.dataCadastro)
                }
                else {
                    Toast.makeText(this, "Registro não encontrado", Toast.LENGTH_LONG).show()
                    }
                }
            else {
                Toast.makeText(this, "Preencha o campo ID", Toast.LENGTH_LONG).show()
            }
        }

        binding.btLimpar.setOnClickListener{
            limpar()
        }

        binding.btEnviarEmail.setOnClickListener {
            val intent: Intent
            val email : String = binding.etEmail.text.toString().trim()
            val nome : String = binding.etNome.text.toString()
            val resumo : String

            resumo ="ID        : " + binding.etId.text.toString()  + "\n" +
                    "Nome     : " + nome      + "\n" +
                    "Telefone: " + binding.etTelefone.text.toString() + "\n" +
                    "Email     : " + email + "\n" +
                    "Data de Cadastro         : " + binding.etDatacadastro.text.toString()

            intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                if (email.isNotEmpty()) {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                }
                putExtra(Intent.EXTRA_SUBJECT, "Informações do contato: " + nome)
                putExtra(Intent.EXTRA_TEXT, resumo)
            }

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, "Nenhum aplicativo de e-mail encontrado", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btEnviarSms.setOnClickListener {
            val intent : Intent
            val telefone : String = binding.etTelefone.text.toString()
            val mensagem : String

            mensagem =  "ID        : " + binding.etId.text.toString()  + "\n" +
                        "Nome     : " + binding.etNome.text.toString()      + "\n" +
                        "Telefone: " + binding.etTelefone.text.toString() + "\n" +
                        "Email     : " + binding.etEmail.text.toString().trim() + "\n" +
                        "Data de Cadastro         : " + binding.etDatacadastro.text.toString()
            intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:" + telefone)
                putExtra("sms_body", mensagem)
            }

            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun limpar(){
        binding.etId.setText("")
        binding.etNome.setText("")
        binding.etTelefone.setText("")
        binding.etEmail.setText("")
        binding.etDatacadastro.setText( obterDataAtual() )
        binding.etNome.requestFocus()
    }
    private fun excluir(){
        val age = Agenda(
            binding.etId.text.toString().toInt(),
            "",
            "",
            "",
            ""
            )
        bd.excluirAgenda(age)
    }
    @SuppressLint("SimpleDateFormat")
    private fun obterDataAtual() : String{
     val dataFormat : String
     val formatador = SimpleDateFormat("dd/MM/yyyy")
     dataFormat = formatador.format(Date())
     return dataFormat
    }
}