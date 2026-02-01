/**
 * 
 */
package fr.n7.stl.minic.ast.instruction.declaration;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.util.Logger;

/**
 * Implementation of the Abstract Syntax Tree node for a constant declaration instruction.
 * @author Marc Pantel
 *
 */
public class ConstantDeclaration implements Instruction, Declaration {

	/**
	 * Name of the constant
	 */
	protected String name;
	
	/**
	 * AST node for the type of the constant
	 */
	protected Type type;
	// to allocate memory (ajouté)
	protected Register register;
	protected int offset;

	/**
	 * AST node for the expression that computes the value of the constant
	 */
	protected Expression value;

	/**
	 * Builds an AST node for a constant declaration
	 * @param _name : Name of the constant
	 * @param _type : AST node for the type of the constant
	 * @param _value : AST node for the expression that computes the value of the constant
	 */
	public ConstantDeclaration(String _name, Type _type, Expression _value) {
		this.name = _name;
		this.type = _type;
		this.value = _value;
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Declaration#getName()
	 */
	@Override
	public String getName() {
		return this.name;
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Declaration#getType()
	 */
	@Override
	public Type getType() {
		return this.type;
	}
	
	/**
	 * Provide the value associated to a name in constant declaration.
	 * @return Value from the declaration.
	 */
	public Expression getValue() {
		return this.value;
	}
	
	/**
	 * Getter for the register used to compute the address of the constant.
	 * @return Register used to compute the address where the constant is stored.
	 */
	public Register getRegister() {
		return this.register;
	}
	
	/**
	 * Getter for the offset used to compute the address of the constant.
	 * @return Offset used to compute the address where the constant is stored.
	 */
	public int getOffset() {
		return this.offset;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	public String toString() {
		return "const " + this.type + " " + this.name + " = " + this.value + ";\n";
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#collect(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		if (_scope.accepts(this)) {
			_scope.register(this);
			return this.value.collectAndPartialResolve(_scope);
		} else {
			Logger.error("Constant : " + this.name + " is already defined");
			return false;
		}
		// throw new SemanticsUndefinedException( "Semantics collectAndPartialResolve is undefined in ConstantDeclaration.");
	}
	
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		if (_scope.accepts(this)) {
			_scope.register(this);
			return this.value.collectAndPartialResolve(_scope);
		} else {
			Logger.error("Constant : " + this.name + " is already defined");
			return false;
		}
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#resolve(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean valResolve = this.value.completeResolve(_scope);
		boolean typeResolve = this.type.completeResolve(_scope);
		return valResolve && typeResolve;
		// throw new SemanticsUndefinedException( "Semantics completeResolve is undefined in ConstantDeclaration.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#checkType()
	 */
	@Override
	public boolean checkType() {
		Type valueType = this.value.getType();
		boolean res = this.type.compatibleWith(valueType) || valueType.compatibleWith(this.type);
		if (!res) {
			Logger.error("Error in ConstantDeclaration " + this.name + ": " + this.type + " vs " + valueType);
		}
		return res;
		// throw new SemanticsUndefinedException( "Semantics checkType is undefined in ConstantDeclaration.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#allocateMemory(fr.n7.stl.tam.ast.Register, int)
	 */
	@Override
	public int allocateMemory(Register _register, int _offset) {
		this.offset = _offset;
		this.register = _register;
		return this.offset + this.type.length();
		// throw new SemanticsUndefinedException( "Semantics allocateMemory is undefined in ConstantDeclaration.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		code.add(_factory.createPush(this.getType().length()));
		code.append(this.value.getCode(_factory));
		code.add(_factory.createStore(this.register, this.offset, this.getType().length()));
		return code;
		//throw new SemanticsUndefinedException( "Semantics getCode is undefined in ConstantDeclaration.");
	}

}
