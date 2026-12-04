package com.taina.meubrecho

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CompraActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compra)

        // Recebe parâmetros da BrechoActivity (passagem de parâmetros via Intent)
        val nomeProduto  = intent.getStringExtra("NOME_PRODUTO") ?: "Produto"
        val precoProduto = intent.getStringExtra("PRECO_PRODUTO") ?: "R$ 0,00"
        val imgProduto   = intent.getIntExtra("IMG_PRODUTO", R.drawable.sainha)

        // Preenche resumo do pedido
        val tvNomeProduto  = findViewById<TextView>(R.id.tvNomeProduto)
        val tvPrecoProduto = findViewById<TextView>(R.id.tvPrecoProduto)
        val imgProdutoView = findViewById<ImageView>(R.id.imgProdutoCompra)
        val tvTotal        = findViewById<TextView>(R.id.tvTotal)

        tvNomeProduto.text  = nomeProduto
        tvPrecoProduto.text = precoProduto
        imgProdutoView.setImageResource(imgProduto)
        tvTotal.text = precoProduto   // total = preço do produto selecionado

        // Referências dos campos
        val etNomeCompleto    = findViewById<EditText>(R.id.etNomeCompleto)
        val etCep             = findViewById<EditText>(R.id.etCep)
        val etEndereco        = findViewById<EditText>(R.id.etEndereco)
        val etTelefoneEntrega = findViewById<EditText>(R.id.etTelefoneEntrega)
        val etEmailConf       = findViewById<EditText>(R.id.etEmailConfirmacao)
        val etNumeroCartao    = findViewById<EditText>(R.id.etNumeroCartao)

        val cbPix      = findViewById<CheckBox>(R.id.cbPix)
        val cbCartao   = findViewById<CheckBox>(R.id.cbCartao)
        val cbBoleto   = findViewById<CheckBox>(R.id.cbBoleto)
        val cbConfirmar = findViewById<CheckBox>(R.id.cbConfirmar)

        val btnFinalizar = findViewById<Button>(R.id.btnFinalizar)
        val btnVoltar    = findViewById<Button>(R.id.btnVoltar)

        // Botão Voltar
        btnVoltar.setOnClickListener {
            finish()
        }

        // Botão Finalizar Pedido
        btnFinalizar.setOnClickListener {

            val nome      = etNomeCompleto.text.toString().trim()
            val cep       = etCep.text.toString().trim()
            val endereco  = etEndereco.text.toString().trim()
            val telefone  = etTelefoneEntrega.text.toString().trim()
            val email     = etEmailConf.text.toString().trim()

            // Validações
            if (nome.isEmpty()) {
                Toast.makeText(this, "Informe seu nome completo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (cep.isEmpty() || cep.length < 8) {
                Toast.makeText(this, "CEP inválido! Informe os 8 dígitos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (endereco.isEmpty()) {
                Toast.makeText(this, "Informe seu endereço!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (telefone.isEmpty()) {
                Toast.makeText(this, "Informe um telefone para contato!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email.isEmpty() || !email.contains("@")) {
                Toast.makeText(this, "Informe um e-mail válido!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validação de pagamento
            val algumPagamento = cbPix.isChecked || cbCartao.isChecked || cbBoleto.isChecked
            if (!algumPagamento) {
                Toast.makeText(this, "Selecione uma forma de pagamento!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Se cartão, verificar número
            if (cbCartao.isChecked && etNumeroCartao.text.toString().trim().length < 16) {
                Toast.makeText(this, "Informe o número completo do cartão (16 dígitos)!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!cbConfirmar.isChecked) {
                Toast.makeText(this, "Confirme que os dados estão corretos!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Tudo certo — pedido confirmado!
            Toast.makeText(
                this,
                "✅ Pedido de $nomeProduto confirmado! Em breve você receberá no e-mail $email.",
                Toast.LENGTH_LONG
            ).show()

            // Volta para a loja após finalizar
            finish()
        }
    }
}
