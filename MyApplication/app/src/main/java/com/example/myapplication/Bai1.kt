

fun printBorder() {
    repeat(23) {
        print("=")
    }
}
// Define the function.
fun printHello () {
    println ("Hello Kotlin")
}
// cái khác printBorder có tham số
fun printBorder(border: String, timesToRepeat: Int) {
    repeat(timesToRepeat) {
        print(border)
    }
    println()
}
fun roll(): Int {
    val randomNumber = (1..6).random()
    return randomNumber
}
val diceRange = 1..6   // phạm vi từ 1 đến 6
val randomNumber = diceRange.random()

fun rollAndPrint() {
    val anotherRandomNumber = (1..6).random()
    println("randomNumber = $randomNumber")
    println("anotherRandomNumber = $anotherRandomNumber")
}

fun main() {
// in ra ctrinh thôi k có hàm
    println("Hello, world!")
    println("This is the text to print!")
//code k có hàm nên bỏ vào fun main để có hàm và in ra luon
    // Assign once, cannot change.
    val age = "5"
    val name = "Rover"
    // Assign and change as needed.
    var roll = 6
    var rolledValue: Int = 4
    // in ra đoạn tuổi trên
    println("You are already ${age}!")
    println("You are already ${age} days old, ${name}!")

    // in ra có hàm ngoài fun main
    // Call the function.
    printHello()


    // Gọi thử printBorder có tham số
    printBorder("*", 10)

// Gọi thử roll
    val dice = roll()
    println("You rolled: $dice")
// in ra randomnumber
    rollAndPrint()
}

