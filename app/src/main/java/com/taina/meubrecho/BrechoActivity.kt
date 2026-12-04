package com.taina.meubrecho

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class BrechoActivity : AppCompatActivity() {

    private lateinit var banco: BancoDadosHelper
    private lateinit var containerProdutos: LinearLayout

    private var quantCarrinho = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_brecho)

        banco = BancoDadosHelper(this)

        containerProdutos =
            findViewById(R.id.containerProdutosBanco)

        val nomeUsuario =
            intent.getStringExtra("NOME_USUARIO") ?: "usuário"

        val tvBoasVindas =
            findViewById<TextView>(R.id.tvBoasVindas)

        tvBoasVindas.text = "Olá, $nomeUsuario! ✮"

        // =================================
        // BARRA DE NAVEGAÇÃO INFERIOR
        // =================================

        // INÍCIO
        findViewById<TextView>(R.id.btnNavInicio)
            .setOnClickListener {
                findViewById<ScrollView>(R.id.scrollPrincipal)
                    .smoothScrollTo(0, 0)
            }

        // LOCALIZAÇÃO
        findViewById<TextView>(R.id.btnNavLocalizacao)
            .setOnClickListener {
                abrirLocalizacao()
            }

        // CÂMERA
        findViewById<TextView>(R.id.btnNavCamera)
            .setOnClickListener {
                abrirCamera()
            }

        // COMPARTILHAR
        findViewById<TextView>(R.id.btnNavCompartilhar)
            .setOnClickListener {
                compartilharLoja()
            }

        // =================================
        // GERENCIAR PRODUTOS
        // =================================

        findViewById<Button>(R.id.btnGerenciarProdutos)
            .setOnClickListener {

                val intent = Intent(
                    this,
                    GerenciarProdutosActivity::class.java
                )

                startActivity(intent)
            }

        // =================================
        // BOTÕES DE COMPRA DOS PRODUTOS
        // =================================

        findViewById<Button>(R.id.btnComprarSaia)
            .setOnClickListener {
                abrirCompra(
                    "Saia",
                    "R$ 59,90",
                    R.drawable.sainha
                )
            }

        findViewById<Button>(R.id.btnComprarBlusinha)
            .setOnClickListener {
                abrirCompra(
                    "Blusinha",
                    "R$ 55,00",
                    R.drawable.blusinha
                )
            }

        findViewById<Button>(R.id.btnComprarMoletom)
            .setOnClickListener {
                abrirCompra(
                    "Moletom",
                    "R$ 69,90",
                    R.drawable.moletom1
                )
            }

        findViewById<Button>(R.id.btnComprarCalca)
            .setOnClickListener {
                abrirCompra(
                    "Calça",
                    "R$ 79,90",
                    R.drawable.calca
                )
            }

        // =================================
        // BOTÃO CARRINHO
        // =================================

        findViewById<Button>(R.id.btnCarrinho)
            .setOnClickListener {

                val mensagem = if (quantCarrinho == 0) {
                    "Seu carrinho está vazio!"
                } else {
                    "Você tem $quantCarrinho item(s) no carrinho."
                }

                Toast.makeText(
                    this,
                    mensagem,
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =================================
    // ATUALIZAR VITRINE AO VOLTAR
    // =================================

    override fun onResume() {
        super.onResume()

        if (::banco.isInitialized &&
            ::containerProdutos.isInitialized
        ) {
            carregarProdutosDoBanco()
        }
    }

    // =================================
    // BUSCAR PRODUTOS NO SQLITE
    // =================================

    private fun carregarProdutosDoBanco() {

        containerProdutos.removeAllViews()

        val lista = banco.listarProdutos()

        if (lista.isEmpty()) {

            val mensagem = TextView(this).apply {
                text = "Nenhum produto cadastrado ainda"
                textSize = 14f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(16, 24, 16, 24)
            }

            containerProdutos.addView(mensagem)
            return
        }

        for (produto in lista) {

            // CARD DO PRODUTO
            val card = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL
                setPadding(20, 16, 20, 16)

                setBackgroundResource(
                    R.drawable.bg_card_produto
                )

                val parametros = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

                parametros.setMargins(8, 8, 8, 12)

                layoutParams = parametros
            }

            // NOME
            val nome = TextView(this).apply {
                text = produto.nome
                textSize = 18f
                setTextColor(Color.rgb(68, 68, 68))
                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )
            }

            // DESCRIÇÃO
            val descricao = TextView(this).apply {
                text = produto.descricao
                textSize = 13f
                setTextColor(Color.GRAY)
                setPadding(0, 6, 0, 8)
            }

            // PREÇO
            val precoFormatado =
                NumberFormat.getCurrencyInstance(
                    Locale("pt", "BR")
                ).format(produto.preco)

            val preco = TextView(this).apply {
                text = precoFormatado
                textSize = 17f
                setTextColor(Color.rgb(220, 135, 180))
                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )
                setPadding(0, 4, 0, 12)
            }

            // BOTÃO COMPRAR
            val btnComprar = Button(this).apply {

                text = "Comprar"
                textSize = 12f

                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        Color.rgb(244, 194, 225)
                    )
                )

                setTextColor(Color.WHITE)

                setOnClickListener {
                    abrirCompra(
                        produto.nome,
                        precoFormatado,
                        R.drawable.sainha
                    )
                }
            }

            // BOTÃO COMPARTILHAR PRODUTO
            val btnCompartilhar = Button(this).apply {

                text = "Compartilhar"
                textSize = 12f

                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        Color.rgb(244, 194, 225)
                    )
                )

                setTextColor(Color.WHITE)

                setOnClickListener {
                    compartilharProduto(
                        produto.nome,
                        produto.descricao,
                        precoFormatado
                    )
                }
            }

            // ADICIONAR ELEMENTOS AO CARD
            card.addView(nome)
            card.addView(descricao)
            card.addView(preco)
            card.addView(btnComprar)
            card.addView(btnCompartilhar)

            containerProdutos.addView(card)
        }
    }

    // =================================
    // COMPARTILHAR PRODUTO
    // =================================

    private fun compartilharProduto(
        nome: String,
        descricao: String,
        preco: String
    ) {

        val intent = Intent(Intent.ACTION_SEND)

        intent.type = "text/plain"

        intent.putExtra(
            Intent.EXTRA_TEXT,
            """
            💗 Meu Brechó

            Confira esse produto!

            ✨ $nome
            📝 $descricao
            💰 $preco

            Reinvente. Reuse. Arrase.
            """.trimIndent()
        )

        startActivity(
            Intent.createChooser(
                intent,
                "Compartilhar produto"
            )
        )
    }

    // =================================
    // LOCALIZAÇÃO
    // =================================

    private fun abrirLocalizacao() {

        try {

            val uri = android.net.Uri.parse(
                "geo:0,0?q=Meu+Brecho+Belem+Para"
            )

            val intent = Intent(
                Intent.ACTION_VIEW,
                uri
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Não foi possível abrir o mapa.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =================================
    // CÂMERA
    // =================================

    private fun abrirCamera() {

        try {

            val intent = Intent(
                "android.media.action.IMAGE_CAPTURE"
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Não foi possível abrir a câmera.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =================================
    // COMPARTILHAR LOJA
    // =================================

    private fun compartilharLoja() {

        val intent = Intent(Intent.ACTION_SEND)

        intent.type = "text/plain"

        intent.putExtra(
            Intent.EXTRA_TEXT,
            """
            💗 Conheça o Meu Brechó!

            ✨ Reinvente. Reuse. Arrase!

            Encontre peças especiais e descubra novos looks!
            """.trimIndent()
        )

        startActivity(
            Intent.createChooser(
                intent,
                "Compartilhar Meu Brechó"
            )
        )
    }

    // =================================
    // ABRIR TELA DE COMPRA
    // =================================

    private fun abrirCompra(
        nomeProduto: String,
        preco: String,
        imgRes: Int
    ) {

        quantCarrinho++

        val btnCarrinho =
            findViewById<Button>(R.id.btnCarrinho)

        btnCarrinho.text =
            "🛍 Carrinho ($quantCarrinho)"

        Toast.makeText(
            this,
            "$nomeProduto adicionado! Finalizando compra...",
            Toast.LENGTH_SHORT
        ).show()

        val intent = Intent(
            this,
            CompraActivity::class.java
        )

        intent.putExtra("NOME_PRODUTO", nomeProduto)
        intent.putExtra("PRECO_PRODUTO", preco)
        intent.putExtra("IMG_PRODUTO", imgRes)

        startActivity(intent)
    }
}
