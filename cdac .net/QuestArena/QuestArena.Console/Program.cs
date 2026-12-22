using QuestArena.Core.Models;

namespace QuestArena.Console;

/// <summary>
/// Session 3: C# Basics, Project References, Classes, Methods, Properties, Constructors & Object Initializers
/// </summary>
internal class Program
{
    static void Main(string[] args)
    {
        System.Console.WriteLine("=== QuestArena: Session 3 - Battle Simulation ===\n");

        // 1. Parameterized Constructor + Object Initializer for 'init' property (Title)
        var hero = new Hero("Aria", maxHp: 120, baseAttack: 20)
        {
            Title = "Shadowblade"
        };

        // 2. Object Initializer with 'required' property (Name)
        var goblin = new Monster
        {
            Name = "Goblin Warchief",
            MaxHp = 110,
            AttackPower = 14
        };

        System.Console.WriteLine($"Hero   : {hero.Name} the {hero.Title} (Lv.{hero.Level}) | HP: {hero.Hp}/{hero.MaxHp}");
        System.Console.WriteLine($"Monster: {goblin.Name} | HP: {goblin.Hp}/{goblin.MaxHp}\n");

        // 3. Method Overloading + Positional vs Named vs Optional Parameters
        int dmg1 = hero.Attack(goblin); // Calls Attack(Monster)
        System.Console.WriteLine($"[Turn 1] Basic Attack -> {goblin.Name} takes {dmg1} dmg (HP: {goblin.Hp}/{goblin.MaxHp})");

        int dmg2 = hero.Attack(goblin, bonusDamage: 5, isCrit: true); // Named parameters
        System.Console.WriteLine($"[Turn 2] Crit Strike  -> {goblin.Name} takes {dmg2} dmg (HP: {goblin.Hp}/{goblin.MaxHp})");

        // 4. Using 'params' for variable-length combo hits
        int dmg3 = hero.ComboAttack(goblin, 1, 1, 2); // 3-hit combo!
        System.Console.WriteLine($"[Turn 3] 3-Hit Combo  -> {goblin.Name} takes {dmg3} dmg (HP: {goblin.Hp}/{goblin.MaxHp})");

        // 5. Readonly computed property (IsAlive) & private set (Level)
        if (!goblin.IsAlive)
        {
            hero.LevelUp();
            System.Console.WriteLine($"\nVictory! {goblin.Name} defeated!");
            System.Console.WriteLine($"{hero.Name} leveled up to Lv.{hero.Level}! MaxHP is now {hero.MaxHp}.");
        }
    }
}
