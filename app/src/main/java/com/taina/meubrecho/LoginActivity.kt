
package com.taina.meubrecho

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var banco: BancoDadosHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        banco = BancoDadosHelper(this)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etSenha = findViewById<EditText>(R.id.etSenha)
        val etTelefone = findViewById<EditText>(R.id.etTelefone)
        val etEmail = findViewById<EditText>(R.id.etEmail)

        val cbLembrar = findViewById<CheckBox>(R.id.cbLembrar)
        val cbTermos = findViewById<CheckBox>(R.id.cbTermos)

        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvErro = findViewById<TextView>(R.id.tvErro)
        val tvModo = findViewById<TextView>(R.id.tvModo)
        val tvSubtitulo = findViewById<TextView>(R.id.tvSubtitulo)
        val tvAlternarModo = findViewById<TextView>(R.id.tvAlternarModo)

        val grupoTelefone = findViewById<View>(R.id.grupoTelefone)
        val grupoEmail = findViewById<View>(R.id.grupoEmail)

        val grupoLembrar = findViewById<View>(R.id.grupoLembrar)

        val preferencias = getSharedPreferences(
            "MeuBrechoPrefs",
            MODE_PRIVATE
        )

        // RECUPERAR USUÁRIO LEMBRADO
        val usuarioSalvo = preferencias.getString(
            "usuario_salvo",
            ""
        )

        if (!usuarioSalvo.isNullOrEmpty()) {
            etUsuario.setText(usuarioSalvo)
            cbLembrar.isChecked = true
        }

        var modoCadastro = false

        // ALTERNAR ENTRE LOGIN E CADASTRO
        fun atualizarModo() {

            tvErro.text = ""

            if (modoCadastro) {

                tvModo.text = "Criar minha conta"
                tvSubtitulo.text = "Cadastre-se para acessar o Meu Brechó!"

                btnEntrar.text = "Cadastrar"

                grupoTelefone.visibility = View.VISIBLE
                grupoEmail.visibility = View.VISIBLE

                grupoLembrar.visibility = View.GONE
                cbTermos.visibility = View.VISIBLE

                tvAlternarModo.text =
                    "Já tem uma conta? Entrar"

            } else {

                tvModo.text = "Bem-vinda ao Meu Brechó!"
                tvSubtitulo.text = "Faça login para acessar a loja! ✮"

                btnEntrar.text = "Entrar"

                grupoTelefone.visibility = View.GONE
                grupoEmail.visibility = View.GONE

                grupoLembrar.visibility = View.VISIBLE
                cbTermos.visibility = View.GONE

                tvAlternarModo.text =
                    "Não tem uma conta? Criar conta"
            }
        }

        atualizarModo()

        tvAlternarModo.setOnClickListener {

            modoCadastro = !modoCadastro

            etSenha.text.clear()
            etTelefone.text.clear()
            etEmail.text.clear()

            cbTermos.isChecked = false

            atualizarModo()
        }

        // BOTÃO ENTRAR OU CADASTRAR
        btnEntrar.setOnClickListener {

            val usuario = etUsuario.text.toString().trim()
            val senha = etSenha.text.toString()

            tvErro.text = ""

            // VALIDAR CAMPOS
            if (usuario.isEmpty() || senha.isEmpty()) {

                tvErro.text = "Preencha usuário e senha!"

                return@setOnClickListener
            }

            if (modoCadastro) {

                val telefone = etTelefone.text.toString().trim()
                val email = etEmail.text.toString().trim()

                // VALIDAR USUÁRIO
                if (!Regex("^[\\p{L}0-9._-]{3,20}$").matches(usuario)) {

                    tvErro.text =
                        "O usuário deve ter de 3 a 20 caracteres, sem espaços."

                    return@setOnClickListener
                }

                // VALIDAR SENHA
                if (senha.length < 6) {

                    tvErro.text =
                        "A senha precisa ter pelo menos 6 caracteres."

                    return@setOnClickListener
                }

                // VALIDAR EMAIL
                if (email.isNotEmpty() &&
                    !Patterns.EMAIL_ADDRESS.matcher(email).matches()
                ) {

                    tvErro.text = "Digite um e-mail válido!"

                    return@setOnClickListener
                }

                // VALIDAR TERMOS
                if (!cbTermos.isChecked) {

                    tvErro.text =
                        "Aceite os termos de uso para continuar."

                    return@setOnClickListener
                }

                // SALVAR USUÁRIO NO SQLITE
                val sucesso = banco.cadastrarUsuario(
                    usuario,
                    senha,
                    email,
                    telefone
                )

                if (sucesso) {

                    Toast.makeText(
                        this,
                        "Conta criada com sucesso! 💗",
                        Toast.LENGTH_LONG
                    ).show()

                    // VOLTAR PARA O LOGIN
                    modoCadastro = false

                    etSenha.text.clear()
                    etEmail.text.clear()
                    etTelefone.text.clear()

                    cbTermos.isChecked = false

                    atualizarModo()

                } else {

                    tvErro.text =
                        "Esse usuário já está cadastrado. Escolha outro."
                }

            } else {

                // VERIFICAR LOGIN NO SQLITE
                val loginValido = banco.validarLogin(
                    usuario,
                    senha
                )

                if (loginValido) {

                    // LEMBRAR USUÁRIO
                    if (cbLembrar.isChecked) {

                        preferencias.edit()
                            .putString("usuario_salvo", usuario)
                            .apply()

                    } else {

                        preferencias.edit()
                            .remove("usuario_salvo")
                            .apply()
                    }

                    Toast.makeText(
                        this,
                        "Login realizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // ABRIR A LOJA
                    val intent = Intent(
                        this,
                        BrechoActivity::class.java
                    )

                    intent.putExtra(
                        "NOME_USUARIO",
                        usuario
                    )

                    intent.putExtra(
                        "LEMBRAR",
                        cbLembrar.isChecked
                    )

                    startActivity(intent)
                    finish()

                } else {

                    tvErro.text =
                        "Usuário ou senha incorretos!"
                }
            }
        }
    }
}
