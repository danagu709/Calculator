package com.gucalculator.app
import kotlin.math.*
class CalculatorEngine{
    fun evaluate(expression:String,degrees:Boolean):Double=Parser(expression,degrees).parse()
    private class Parser(private val s:String,private val degrees:Boolean){
        private var p=0
        fun parse():Double{val v=expr();skip();if(p!=s.length)error("Unexpected input");return v}
        private fun expr():Double{var v=term();while(true){skip();v=when{match('+')->v+term();match('-')->v-term();else->return v}}}
        private fun term():Double{var v=power();while(true){skip();v=when{match('*')->v*power();match('/')->v/power();startsPrimary()->v*power();else->return v}}}
        private fun power():Double{val v=postfix();skip();return if(match('^'))v.pow(power())else v}
        private fun postfix():Double{var v=unary();while(true){skip();v=when{match('!')->fact(v);match('%')->v/100.0;else->return v}}}
        private fun unary():Double{skip();return when{match('+')->unary();match('-')->-unary();else->primary()}}
        private fun primary():Double{
            skip()
            if(match('(')){val v=expr();expect(')');return v}
            if(match('π'))return PI
            if(match('e'))return E
            val name=readName()
            if(name!=null){
                val a=if(match('(')){val v=expr();expect(')');v}else primary()
                return when(name.lowercase()){"sin"->sin(angle(a));"cos"->cos(angle(a));"tan"->tan(angle(a));"log"->log10(a);"ln"->ln(a);"sqrt"->sqrt(a);"cbrt"->cbrt(a);"abs"->abs(a);else->error("Unknown function")}
            }
            val st=p
            while(p<s.length&&(s[p].isDigit()||s[p]=='.'))p++
            if(st==p)error("Number expected")
            return s.substring(st,p).toDouble()
        }
        private fun startsPrimary():Boolean{skip();if(p>=s.length)return false;val c=s[p];return c.isDigit()||c=='.'||c=='('||c=='π'||c=='e'||c.isLetter()}
        private fun fact(v:Double):Double{if(v<0||v!=floor(v)||v>170)error("Invalid factorial");var r=1.0;for(i in 2..v.toInt())r*=i;return r}
        private fun angle(v:Double)=if(degrees)Math.toRadians(v)else v
        private fun readName():String?{skip();val st=p;while(p<s.length&&s[p].isLetter())p++;return if(st==p)null else s.substring(st,p)}
        private fun skip(){while(p<s.length&&s[p].isWhitespace())p++}
        private fun match(c:Char):Boolean{skip();if(p<s.length&&s[p]==c){p++;return true};return false}
        private fun expect(c:Char){if(!match(c))error("Expected $c")}
    }
}
