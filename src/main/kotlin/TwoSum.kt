/**
 * You are given an array of integers nums and an integer target, return indices
 * of the two numbers such that they add up to target. You may assume that each
 * input would have exactly one solution, and you may not use the same element
 * twice. You can return the answer in any order.
 */
fun main() {
    println("nums = [2,7,11,15], target = 9")
    val r: IntArray = twoSum(intArrayOf(2, 7, 11, 15), 9)
    println("\tindices = ${r.contentToString()}")
}

fun twoSum(nums: IntArray, target: Int): IntArray {
    return intArrayOf()
}
