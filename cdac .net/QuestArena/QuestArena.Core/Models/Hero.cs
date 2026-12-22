namespace QuestArena.Core.Models;

/// <summary>
/// Represents the player's Hero in QuestArena.
/// Covers Session 3: Fields, Properties (get/set/private set/init/readonly),
/// Constructors, Method Overloading, Optional/Named/Positional Params,
/// params array, Local Functions, and Destructors.
/// </summary>
public class Hero
{
    // Private backing fields
    private int _hp;
    private readonly int _baseAttack;

    // Auto-implemented properties
    public string Name { get; set; }

    // 'init' allows setting via Object Initializer, but makes it readonly afterward
    public string Title { get; init; } = "Adventurer";

    // Readonly from outside using 'private set' accessor
    public int Level { get; private set; } = 1;

    public int MaxHp { get; private set; }

    // Property with validation in 'set'
    public int Hp
    {
        get => _hp;
        set => _hp = Math.Clamp(value, 0, MaxHp);
    }

    // Pure readonly computed property (no setter)
    public bool IsAlive => Hp > 0;

    // Constructor chaining: default -> parameterized
    public Hero() : this("Unknown Hero", maxHp: 100, baseAttack: 15) { }

    public Hero(string name, int maxHp, int baseAttack)
    {
        Name = name;
        MaxHp = maxHp;
        _hp = maxHp;
        _baseAttack = baseAttack;
    }

    // Method Overloading (1): simple basic attack
    public int Attack(Monster target)
    {
        return Attack(target, bonusDamage: 0, isCrit: false);
    }

    // Method Overloading (2): with Optional Parameters
    public int Attack(Monster target, int bonusDamage = 0, bool isCrit = false)
    {
        // Local function: helper scoped strictly inside Attack()
        int ComputeDamage(int raw) => isCrit ? raw * 2 : raw;

        int totalDamage = ComputeDamage(_baseAttack + bonusDamage);
        target.TakeDamage(totalDamage);
        return totalDamage;
    }

    // Using 'params': accepts variable number of combo hit multipliers
    public int ComboAttack(Monster target, params int[] hitMultipliers)
    {
        int totalDamage = 0;
        foreach (int mult in hitMultipliers)
        {
            totalDamage += _baseAttack * mult;
        }

        target.TakeDamage(totalDamage);
        return totalDamage;
    }

    public void LevelUp()
    {
        Level++;
        MaxHp += 20;
        Hp = MaxHp;
    }

    // Destructor (Finalizer): called non-deterministically by GC when object is collected.
    // Rarely needed in modern .NET unless holding unmanaged resources directly.
    ~Hero()
    {
        // Avoid Console.WriteLine or heavy work in real finalizers!
    }
}
